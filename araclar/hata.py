import os,re,html,sys
for r,d,fs in os.walk(sys.argv[1]):
    for f in fs:
        if f.endswith('.html') and 'Yolda' in f:
            s=open(os.path.join(r,f),encoding='utf-8',errors='replace').read()
            print(f[-40:],re.findall(r'<div class="counter">([^<]*)</div>',s))
            for m in re.finditer(r'<h3 class="failures">([^<]*)</h3>[\s\S]*?<pre>([\s\S]*?)</pre>',s): print('  XX',m.group(1),html.unescape(m.group(2))[:700].replace('\n',' | '))
