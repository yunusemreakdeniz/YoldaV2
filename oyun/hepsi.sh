KN="tavan=0&on=0&ton=ffffff&zemin=.0001&far=0&drl=0&stop=0"
python katcek.py hero vitrin 1400 760 2 "kp=-2.9,1.0,6.4,0,.62,0&fov=24&teker=.32" "tavan=1.2&kenar=0&arka=0&far=1.1" "$KN&kenar=1.5&arka=1.4" mat
DG=.46 python katcek.py arka cek 1000 560 2 "yaw=3.14159&fov=13&y=2.1&tek=0" "a=1" "" mat
DG=.46 python katcek.py on cek 1000 560 2 "yaw=-.72&fov=17&y=1.5&tek=.3" "a=1" "" mat
DG=.46 python katcek.py yan cek 1000 560 2 "yaw=.95&fov=21&y=1.25&tek=0" "a=1" "" mat
DG=.4 python katcek.py profil cek 1200 552 2 "yaw=-1.5708&y=1.0&fov=17&tek=0" "a=1" "" mat
DG=.4 python katcek.py ust cek 700 900 2 "yaw=0&fov=26&kp=0,8.5,-8.2,0,.5,.1" "a=1" "" mat
C1="kp=1.75,.66,4.1,.62,.66,1.95&fov=17"; C2="kp=8.2,.80,0,0,.60,0&fov=22&zeminisik=.004&zopak=.62"; C3="kp=-2.9,.40,5.3,-.1,.62,.6&fov=27&zopak=.62&zeminisik=.035&teker=.32"
python katcek.py c1 vitrin 1440 666 2 "$C1&on=0" "tavan=.5&kenar=0&arka=0&far=.02&drl=.02" "$KN&kenar=1.3&arka=1"
python katcek.py c3 vitrin 1440 666 2 "$C3" "tavan=1.3&kenar=0&arka=0&far=.02&drl=.02" "$KN&kenar=1.5&arka=1"
G="boya=8b9298&plk=1"
node --no-warnings cek.mjs 1440 666 2 "src/vitrin.html?$C2&siyah=1&tavan=0&kenar=0&on=0&arka=0&ust=-1.6,3.2,.35,34&stop=.6&far=.1&drl=.6&dogru=.4=>kat/kb_c2K.png" "src/vitrin.html?$C2&siyah=1&tavan=0&kenar=0&on=0&arka=0&boy=5&ton=ffffff&zemin=.0001&stop=0&far=0&drl=0&dogru=.4=>kat/kb_c2RK.png" \
 "src/vitrin.html?$C1&tavan=.5&on=0&kenar=1.3&far=.02&drl=.02&$G=>kat/c1_0.png" "src/vitrin.html?$C1&tavan=.5&on=0&kenar=1.3&far=.02&drl=1.6&$G=>kat/c1_1.png" "src/vitrin.html?$C1&tavan=.5&on=0&kenar=1.3&hale=.55&$G=>kat/c1_2.png" \
 "src/vitrin.html?$C3&tavan=1.3&kenar=1.5&far=.02&drl=.02&$G=>kat/c3_0.png" "src/vitrin.html?$C3&tavan=1.3&kenar=1.5&yer=30&far=1.2&$G=>kat/c3_1.png" | grep -v "tamam\|PLAKA"
python katpaket.py
