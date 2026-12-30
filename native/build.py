#!/usr/bin/env python3
"""Host only: files/porter (a fingerprint pack, no stock code) from native/NemWifi.java and the stock app.

  build.py <smali dir> <apk>     HKMC_WifiSettings of one build: `baksmali d -a 17` of its deodexed dex, and its apk

Needs a JDK, d8, baksmali and PORTER, NEMESIS's tools/porter.sh.
"""
import os, re, shutil, subprocess, sys, tempfile
from pathlib import Path

APP = 'HKMC_WifiSettings'
N = Path(__file__).resolve().parent
P = 'com/hkmc/wifisettings/'
NEM = 'Lcom/hkmc/wifisettings/NemWifi;'
WM = 'Landroid/net/wifi/WifiManager;'
L = 'Landroid/net/wifi/WifiManager$ActionListener;)V'


def run(*a):
    subprocess.run([str(x) for x in a], check=True)


def edit(f):
    """the page's connect() calls go to NemWifi, and what cancels a connection cancels ours; returns (connects, cancels)"""
    t = f.read_text()
    t, n = re.subn(r'invoke-virtual (\{[^}]*\}), %s->connect\((I|Landroid/net/wifi/WifiConfiguration;)%s' % (re.escape(WM), re.escape(L)),
                   lambda m: 'invoke-static %s, %s->connect(%s%s%s' % (m[1], NEM, WM, m[2], L), t)
    # setConnectingCancel(true): in bt.onClick (the popup's Cancel) and onPause, not in z(), which clears it
    c = 0
    out = []
    for m in t.split('.method '):
        call = '    invoke-virtual {'
        if '->setConnectingCancel(Z)V' in m and ('onPause()V' in m.split('\n')[0] or 'onClick(' in m.split('\n')[0]):
            ls = m.split('\n')
            i = next(k for k, l in enumerate(ls) if '->setConnectingCancel(Z)V' in l and l.startswith(call))
            ls[i:i] = ['    invoke-static {}, %s->cancel()V' % NEM, '']
            m = '\n'.join(ls)
            c += 1
        out.append(m)
    t = '.method '.join(out)
    if n or c:
        f.write_text(t)
    return n, c


def main(smali, apk):
    with tempfile.TemporaryDirectory() as w:
        w = Path(w)
        fake = [p for p in (N / 'tests/fake').rglob('*.java')]
        run('javac', '--release', '8', '-nowarn', '-Xlint:-options', '-d', w / 'cls', N / 'NemWifi.java', *fake)
        (w / 'dex').mkdir()
        run('d8', '--release', '--min-api', '17', '--classpath', w / 'cls', '--output', w / 'dex', w / 'cls' / (P + 'NemWifi.class'))
        run('baksmali', 'd', '-a', '17', '--debug-info', 'false', '-o', w / 'own', w / 'dex/classes.dex')
        for d in ('stock', 'patched'):
            shutil.copytree(smali, w / 'u/ref' / d / (APP + '_smali'))
        pt = w / 'u/ref/patched' / (APP + '_smali')
        got = [edit(f) for f in sorted((pt / P).glob('*.smali'))]
        n, c = sum(g[0] for g in got), sum(g[1] for g in got)
        if (n, c) != (5, 2):
            sys.exit('%d connect() calls and %d cancels, not 5 and 2: another build of the app' % (n, c))
        shutil.copy(w / 'own' / (P + 'NemWifi.smali'), pt / P)
        (w / 'apk').mkdir()
        shutil.copy(apk, w / 'apk' / (APP + '.apk'))
        run('bash', os.environ['PORTER'], 'pack', '--fp', w / 'u', w / 'pack', w / 'apk', APP)
        out = N.parent / 'files/porter'
        shutil.rmtree(out, ignore_errors=True)
        shutil.copytree(w / 'pack', out)


main(Path(sys.argv[1]), Path(sys.argv[2]))
