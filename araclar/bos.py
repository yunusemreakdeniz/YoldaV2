import sys,glob,os,re
# Gradle raporunda 0 test çalışan sınıf/metot klasörlerini yazar
k=sys.argv[1]
for d in sorted(os.listdir(k)):
    if not d.startswith('Yolda'): continue
    n=0
    for f in glob.glob(glob.escape(os.path.join(k,d))+'/**/index.html',recursive=True):
        m=re.search(r'id="tests">\s*<div class="counter">(\d+)',open(f,encoding='utf-8',errors='ignore').read())
        if m: n+=int(m.group(1))
    print(('BOS! ' if n==0 else 'calisan %d '%n)+d)
