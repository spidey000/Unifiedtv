#!/usr/bin/env python3
"""Capture the real debug APK using a physical AVD framebuffer per resolution.

Requires ANDROID_HOME and an existing Android TV AVD. No TMDB key or permissions
are inserted. PNG dimensions and settings headings are verified before success.
"""
import argparse
import json
import os
from pathlib import Path
import re
import struct
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET

p = argparse.ArgumentParser()
p.add_argument('--avd', default='unifiedtv')
p.add_argument('--apk', type=Path, required=True)
p.add_argument('--output', type=Path, required=True)
p.add_argument('--software', action='store_true')
p.add_argument('--resolutions', nargs='+', choices=['720p','1080p','4k'], default=['720p','1080p','4k'])
a = p.parse_args()
a.output.mkdir(parents=True, exist_ok=True)
sdk = Path(os.environ['ANDROID_HOME'])
avd_home = Path(os.environ.get('ANDROID_AVD_HOME', str(Path.home()/'.android/avd')))
config = avd_home/(a.avd+'.avd')/'config.ini'
adb = str(sdk/'platform-tools/adb')
pkg = 'io.github.spidey000.unifiedtv'
component = pkg+'/com.gathin.tvhome.MainActivity'
records = []
expected_size = (1920,1080)

def cmd(*args, input_data=None):
    for attempt in range(6):
        r = subprocess.run([adb,*map(str,args)], stdout=subprocess.PIPE,
                           stderr=subprocess.PIPE, timeout=45, input=input_data)
        if not r.returncode:
            return r.stdout
        error = (r.stderr or r.stdout).decode(errors='replace').strip()
        disconnected = re.search(r"device(?: '[^']+')? (?:offline|not found)|no devices/emulators found",
                                 error, re.IGNORECASE)
        if attempt < 5 and disconnected:
            time.sleep(1)
            continue
        raise RuntimeError(error or f'adb {args[0]} exited with status {r.returncode}')

def key(*keys):
    cmd('shell','input','keyevent',*keys)
    time.sleep(.4)

def hierarchy():
    # A cold UHD emulator can still be handing off from the system launcher.
    # Use a fresh path per attempt so an unsuccessful dump cannot reuse stale focus.
    for attempt in range(4):
        if attempt:
            time.sleep(.75)
        path = f'/data/local/tmp/unifiedtv-window-{time.monotonic_ns()}.xml'
        result = cmd('shell', 'uiautomator', 'dump', path)
        xml = cmd('exec-out', 'cat', path)
        try:
            nodes = list(ET.fromstring(xml).iter('node'))
        except ET.ParseError as exc:
            reason = f'{exc}: {result[:120]!r} {xml[:120]!r}'
            continue
        if any(node.get('package') == pkg for node in nodes):
            return xml, nodes
        reason = 'UnifiedTV window is not visible'
    raise AssertionError('Cannot capture the active window: ' + reason)

def await_text(label):
    for _ in range(5):
        _, nodes = hierarchy()
        if any(x.get('text') == label and int(re.match(r'\[(\d+),', x.get('bounds', '[0,0]'))[1]) > expected_size[0]*.2 for x in nodes):
            return
        time.sleep(1)
    raise AssertionError('Expected screen heading: '+label)

def capture(name):
    time.sleep(.5)
    xml, nodes = hierarchy()
    png = cmd('exec-out','screencap','-p')
    actual = struct.unpack('>II',png[16:24])
    if actual != expected_size:
        raise AssertionError(f'{name}: expected {expected_size}, got PNG {actual}')
    (a.output/(name+'.png')).write_bytes(png)
    (a.output/(name+'.xml')).write_bytes(xml)
    focus = [x.attrib for x in nodes if x.get('focused') == 'true']
    if not focus:
        raise AssertionError(name+': DPAD focus is not visible')
    records.append({'screen':name,'pixels':actual,'focused':focus})
    (a.output/'results.json').write_text(json.dumps(records,indent=2,ensure_ascii=False))
    print('Captured',name,actual,flush=True)
    return nodes

def check_ambient_theme():
    """Check a real color change, activity recreation and grid navigation on the disposable TV."""
    def open_screen(action):
        cmd('shell', 'am', 'force-stop', pkg)
        cmd('shell', 'am', 'start', '-W', '-n', component, '-a', 'com.gathin.tvhome.action.' + action)

    def focused(nodes):
        return next(node for node in nodes if node.get('focused') == 'true')

    open_screen('LAUNCHER_SETTINGS')
    await_text('Apariencia')
    key(22, 22, 22, 23)  # Enter swatches, move to Verde, choose it.
    await_text('#26BC91')
    if focused(capture('accent_settings')).get('text') != 'Verde':
        raise AssertionError('The selected swatch lost focus on recreation')

    open_screen('APP_LIBRARY')
    key(22)
    nodes = capture('accent_apps')
    apps = [node for node in nodes if node.get('class') == 'android.widget.FrameLayout'
            and node.get('focusable') == 'true' and node.get('content-desc')]
    if not apps or focused(nodes) != apps[0]:
        raise AssertionError('RIGHT from Apps should enter the first installed application')
    for app in apps[:6]:
        left, top, right, bottom = map(int, re.findall(r'\d+', app.get('bounds')))
        if abs((right-left) / (bottom-top) - 16/9) > .035:
            raise AssertionError('Unexpected banner aspect or clipped focus: ' + app.get('bounds'))
    # Follow a column to the bottom, including short last rows, and reverse the move.
    index = min(1, len(apps)-1)
    if index:
        key(22)
    while (index // 6 + 1) * 6 < len(apps):
        index = min(index + 6, len(apps)-1)
        key(20)
    key(20)
    if focused(capture('accent_sources')).get('text') != 'Gestionar fuentes de streaming':
        raise AssertionError('DOWN from the final row should reach source management')
    key(19)
    if focused(capture('accent_return')).get('content-desc') != apps[index].get('content-desc'):
        raise AssertionError('UP from source management should restore the same app')

def check_catalog_navigation():
    """Exercise the debug APK on a disposable AVD using local catalog responses."""
    def cache(endpoint, response):
        # UnifiedCatalogApi.request uses Integer.toHexString(String.hashCode()).
        code = 0
        for char in endpoint:
            code = (31 * code + ord(char)) & 0xffffffff
        path = f'cache/unifiedtv_json/v2_ES_{code:x}.json'
        cmd('shell', f"run-as {pkg} sh -c 'cat > {path}'",
            input_data=json.dumps(response).encode())

    cmd('shell', 'am', 'force-stop', pkg)
    cmd('shell', 'run-as', pkg, 'mkdir', '-p', 'cache/unifiedtv_json')
    # Non-URL poster paths keep the test independent of the image CDN.
    movies = [dict(id=i, title=f'Prueba {i}', poster_path='local', release_date='2025-01-01')
              for i in range(1, 5)]
    for endpoint in ('/trending/movie/day?language=es-ES', '/trending/movie/week?language=es-ES',
                     '/movie/now_playing?language=es-ES&region=ES', '/movie/popular?language=es-ES',
                     '/movie/top_rated?language=es-ES'):
        cache(endpoint, {'results': movies})
    for movie in movies:
        cache(f"/movie/{movie['id']}/watch/providers", {'results': {}})
    prefs = (b'<map><boolean name="update_auto_check" value="false" />'
             b'<boolean name="continue_home" value="false" />'
             b'<string name="tmdb_v3_api_key">offline-fixture</string></map>')
    cmd('shell', f"run-as {pkg} sh -c 'cat > shared_prefs/unifiedtv_catalog.xml'", input_data=prefs)
    cmd('shell', 'am', 'start', '-W', '-n', component)
    time.sleep(2)
    for name, direction, expected in [
            ('watch', 22, 'Ver ahora · Prueba 1'), ('info', 22, 'Más información · Prueba 1'),
            ('next', 22, 'Ver ahora · Prueba 2'), ('previous', 21, 'Más información · Prueba 1'),
            ('first_card', 20, 'Prueba 1'), ('second_card', 22, 'Prueba 2'),
            ('back_card', 21, 'Prueba 1'), ('rail', 21, 'Inicio'), ('return', 22, 'Prueba 1')]:
        key(direction)
        capture('catalog_' + name)
        focused = records[-1]['focused']
        if not any(node.get('content-desc') == expected or node.get('text') == expected
                   for node in focused):
            raise AssertionError(f'{name}: expected {expected}, got {focused}')

    # Reversing the rail animation during a key burst must keep the same card.
    key(*([21, 22] * 4))
    focused = [n for n in capture('catalog_rapid_rail') if n.get('focused') == 'true']
    if not any(n.get('content-desc') == 'Prueba 1' for n in focused):
        raise AssertionError('Rapid rail open/close lost the selected card')


def check_app_blocks():
    """Install entries on the disposable TV so DPAD crosses an actual block boundary."""
    tools = sdk / 'build-tools' / '34.0.0'
    with tempfile.TemporaryDirectory(prefix='unifiedtv-grid-') as scratch:
        root = Path(scratch)
        signing_key = root / 'fixture.jks'
        subprocess.run(['keytool', '-genkeypair', '-keystore', str(signing_key), '-storepass',
                        'fixture-key', '-keypass', 'fixture-key', '-alias', 'fixture',
                        '-keyalg', 'RSA', '-dname', 'CN=UnifiedTV CI fixture', '-validity', '2'],
                       check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        manifest = root / 'AndroidManifest.xml'
        apks = []
        for i in range(1, 32):
            path = root / f'fixture{i:02}.apk'
            manifest.write_text(f"""<manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="io.github.unifiedtv.fixture.block{i:02}">
              <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="34"/>
              <application android:label="ZZ Fixture {i:02}" android:hasCode="false">
                <activity android:name="android.app.Activity" android:exported="true">
                  <intent-filter>
                    <action android:name="android.intent.action.MAIN"/>
                    <category android:name="android.intent.category.LEANBACK_LAUNCHER"/>
                  </intent-filter>
                </activity>
              </application>
            </manifest>""")
            subprocess.run([str(tools / 'aapt'), 'package', '-M', str(manifest), '-I',
                            str(sdk / 'platforms/android-34/android.jar'), '-F', str(path)],
                           check=True)
            subprocess.run([str(tools / 'apksigner'), 'sign', '--ks', str(signing_key),
                            '--ks-pass', 'pass:fixture-key', str(path)], check=True)
            apks.append(path)
        for start in range(0, len(apks), 8):
            cmd('install-multi-package', *apks[start:start + 8])

    cmd('shell', 'am', 'force-stop', pkg)
    cmd('shell', 'am', 'start', '-W', '-n', component, '-a',
        'com.gathin.tvhome.action.APP_LIBRARY')
    key(22, 22, 22, 22, 22, 22, 20)
    def focus(name):
        return next(n for n in capture(name) if n.get('focused') == 'true')
    before = focus('blocks_start').get('content-desc')
    match = re.fullmatch(r'ZZ Fixture (\d+)', before)
    if not match:
        raise AssertionError(f'Expected an installed fixture, got {before}')
    expected = f'ZZ Fixture {int(match[1]) + 18:02}'
    key(20, 20, 20)
    if focus('blocks_crossed').get('content-desc') != expected:
        raise AssertionError('Crossing a block should keep the selected column')
    key(19, 19, 19)
    if focus('blocks_reversed').get('content-desc') != before:
        raise AssertionError('UP should return through the previous block')
    key(20, 20, 20, 20)
    last = focus('blocks_last_row').get('content-desc')
    if last != 'ZZ Fixture 31':
        key(20)
        last = focus('blocks_last_partial_row').get('content-desc')
        if last != 'ZZ Fixture 31':
            raise AssertionError('The final incomplete row must be reachable')
    key(20)
    if focus('blocks_footer').get('text') != 'Gestionar fuentes de streaming':
        raise AssertionError('The footer should follow the final row')
    key(19)
    if focus('blocks_last_return').get('content-desc') != last:
        raise AssertionError('UP from the footer should restore the same app')


def display_ready(size, density):
    # Android 16 may reconnect ADB just after sys.boot_completed. Wait for the
    # window manager and the package manager before installing or sending input.
    if cmd('shell', 'getprop', 'sys.boot_completed').strip() != b'1':
        return False
    for setting, wanted in [('size', size), ('density', str(density))]:
        current = cmd('shell', 'wm', setting).decode().strip()
        # wm lists the active override after the physical value, if one exists.
        if not current.endswith(': ' + wanted):
            cmd('shell', 'wm', setting, wanted)
            return False
    return cmd('shell', 'pm', 'path', 'android').startswith(b'package:')

def configure(width,height,density):
    values = dict(line.split('=',1) for line in config.read_text().splitlines() if '=' in line)
    values = {k.strip():v.strip() for k,v in values.items()}
    values.update({'hw.lcd.width':str(width),'hw.lcd.height':str(height),
                   'hw.lcd.density':str(density),'skin.name':f'{width}x{height}',
                   'skin.dynamic':'no','showDeviceFrame':'no'})
    values.pop('skin.path',None)
    config.write_text('\n'.join(k+'='+v for k,v in values.items())+'\n')

env = os.environ.copy()
if a.software:
    env['ANDROID_I_WANT_MY_TCG'] = 'yes'
for label,width,height,density in [('720p',1280,720,213),('1080p',1920,1080,320),('4k',3840,2160,640)]:
    if label not in a.resolutions:
        continue
    expected_size = (width,height)
    size = f'{width}x{height}'
    configure(width,height,density)
    # Generate/load the host ADB key before the emulator copies its public key.
    # Starting both together races into an unauthorized device on fresh runners.
    cmd('start-server')
    args = [str(sdk/'emulator/emulator'),'-avd',a.avd,'-skin',size,'-no-window',
            '-no-audio','-no-boot-anim','-no-snapshot','-gpu','swiftshader_indirect','-memory','2048']
    if a.software:
        args += ['-accel','off']
    with (a.output/('emulator-'+size+'.log')).open('w') as log:
        emu = subprocess.Popen(args,env=env,stdout=log,stderr=subprocess.STDOUT)
        try:
            deadline = time.monotonic() + 300
            ready = False
            while time.monotonic() < deadline:
                if emu.poll() is not None:
                    raise RuntimeError('Emulator exited; inspect emulator-'+size+'.log')
                try:
                    # Require two good probes across the brief post-boot restart.
                    if display_ready(size, density):
                        if ready:
                            break
                        ready = True
                    else:
                        ready = False
                except (RuntimeError, subprocess.TimeoutExpired) as exc:
                    ready = False
                    print('Waiting for Android TV services:', str(exc)[:160], flush=True)
                time.sleep(2)
            else:
                raise TimeoutError('Android TV did not boot within five minutes')
            print(cmd('shell','wm','size').decode(),flush=True)
            cmd('install','-r',str(a.apk.resolve()))
            cmd('shell','am','force-stop',pkg)
            # Isolate screenshots from release announcements in this disposable AVD.
            # Production defaults remain unchanged; no account or API key is seeded.
            cmd('shell','run-as',pkg,'mkdir','-p','shared_prefs')
            prefs = b'<map><boolean name="update_auto_check" value="false" /></map>'
            cmd('shell',f"run-as {pkg} sh -c 'cat > shared_prefs/unifiedtv_catalog.xml'",
                input_data=prefs)
            for page in ['HOME','MOVIES','SERIES','WATCH','SEARCH','APPS','LIVE']:
                cmd('shell','am','force-stop',pkg)
                cmd('shell','am','start','-W','-n',component)
                time.sleep(1)
                index = ['HOME','MOVIES','SERIES','SEARCH','WATCH','APPS','LIVE'].index(page)
                if index:
                    key(*([20]*index),23)
                capture(size+'_'+page.lower())
                key(22)
                capture(size+'_'+page.lower()+'_focus')
                if page == 'HOME' and width == 1920:
                    if records[-1]['focused'][0].get('text') != 'Configurar TMDB':
                        raise AssertionError('RIGHT should enter the setup action before linking TMDB')
                    key(23)
                    await_text('Catálogo')
                key(4)
            if width == 1920:
                # A fresh bridge instance must receive the explicit settings action.
                cmd('shell','am','force-stop',pkg)
                cmd('shell','am','start','-W','-n',component,'-a','com.gathin.tvhome.action.LAUNCHER_SETTINGS')
                headings = ['Apariencia','Catálogo','Plataformas','Seguir viendo',
                            'Actualizaciones','Permisos y funcionamiento','Recuperación','Información']
                sections = ['appearance','catalog','platforms','watch','updates','permissions','recovery','about']
                for i,(section,heading) in enumerate(zip(sections,headings)):
                    if i:
                        key(20,23)
                    await_text(heading)
                    capture(size+'_settings_'+section)
                check_ambient_theme()
                check_catalog_navigation()
                check_app_blocks()
        finally:
            try:
                cmd('emu','kill')
            except (RuntimeError,subprocess.TimeoutExpired):
                emu.terminate()
            try:
                emu.wait(timeout=15)
            except subprocess.TimeoutExpired:
                emu.kill()
            cmd('kill-server')
