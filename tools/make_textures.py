import zlib,struct,json,os,random
R='src/main/resources/'
def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d))
def png(path,w,h,px):
    os.makedirs(os.path.dirname(R+path),exist_ok=True)
    raw=b"".join(b"\0"+bytes(v for x in range(w) for v in px[y][x]) for y in range(h))
    open(R+path,'wb').write(b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",w,h,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw))+ch(b"IEND",b""))
def new(w,h,c=(0,0,0,0)): return [[c]*w for _ in range(h)]
def rect(p,x,y,w,h,c):
    for j in range(y,y+h):
        for i in range(x,x+w): p[j][i]=c
random.seed(5)
def noisy(c,n=5):
    p=new(16,16)
    for y in range(16):
        for x in range(16):
            d=random.randint(-n,n); p[y][x]=tuple(max(0,min(255,v+d)) for v in c)+(255,)
    return p
GREEN=(28,150,72); DARK=(16,100,48); WHITE=(236,240,236)
blocks={}
p=noisy(WHITE); rect(p,0,15,16,1,(200,208,200,255)); rect(p,15,0,1,16,(200,208,200,255)); blocks['bank_wall']=p
p=noisy(GREEN); rect(p,0,0,16,1,(70,190,110,255)); rect(p,0,15,16,1,DARK+(255,)); blocks['bank_panel']=p
p=noisy((210,214,212)); 
for y in range(16):
    for x in range(16):
        if (x<8)!=(y<8): p[y][x]=(120,160,135,255)
blocks['bank_floor']=p
p=noisy((150,105,65)); rect(p,0,0,16,4,GREEN+(255,)); rect(p,0,4,16,1,(240,200,70,255)); blocks['bank_counter']=p
p=noisy(GREEN,3)
for y,w in zip(range(3,13),(2,4,6,8,8,8,8,6,4,2)): rect(p,8-w//2,y,w,1,WHITE+(255,))
for y,w in zip(range(5,11),(2,4,4,4,4,2)): rect(p,8-w//2,y,w,1,(80,220,130,255))
blocks['bank_sign']=p
p=noisy((255,244,200),4); 
for e in ((0,0,16,1),(0,15,16,1),(0,0,1,16),(15,0,1,16)): rect(p,*e,(150,150,150,255))
blocks['bank_lamp']=p
p=new(16,16,(170,225,205,60))
for e in ((0,0,16,1),(0,15,16,1),(0,0,1,16),(15,0,1,16)): rect(p,*e,DARK+(255,))
for i in range(3,8): p[i][10-i]=(255,255,255,140)
blocks['bank_glass']=p
names={'bank_wall':('Белая стена банка','Bank Wall'),'bank_panel':('Зелёная панель банка','Bank Panel'),'bank_floor':('Плитка банка','Bank Floor'),
 'bank_counter':('Стойка банка','Bank Counter'),'bank_sign':('Эмблема Изумруд-банка','Emerald Bank Emblem'),'bank_lamp':('Банковский светильник','Bank Lamp'),'bank_glass':('Банковское стекло','Bank Glass')}
def js(path,obj):
    os.makedirs(os.path.dirname(R+path),exist_ok=True); json.dump(obj,open(R+path,'w'),ensure_ascii=False)
for n,p in blocks.items():
    png(f'assets/bankmod/textures/block/{n}.png',16,16,p)
    m={"parent":"minecraft:block/cube_all","textures":{"all":f"bankmod:block/{n}"}}
    if n=='bank_glass': m["render_type"]="minecraft:translucent"
    js(f'assets/bankmod/models/block/{n}.json',m)
    js(f'assets/bankmod/blockstates/{n}.json',{"variants":{"":{"model":f"bankmod:block/{n}"}}})
    js(f'assets/bankmod/models/item/{n}.json',{"parent":f"bankmod:block/{n}"})
    js(f'data/bankmod/loot_tables/blocks/{n}.json',{"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":f"bankmod:{n}"}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]})
for i,lang in enumerate(('ru_ru','en_us')):
    d=json.load(open(R+f'assets/bankmod/lang/{lang}.json'))
    d.update({f'block.bankmod.{n}':v[i] for n,v in names.items()})
    d['entity.bankmod.banker']=('Банкир','Banker')[i]; d['entity.bankmod.collector']=('Коллектор','Collector')[i]
    js(f'assets/bankmod/lang/{lang}.json',d)
# текстуры NPC 64x64
def c(*v): return v+(255,)
def npc(name,suit,shirt,tie,hair,shoes):
    p=new(64,64); skin=c(214,160,120)
    rect(p,0,8,32,8,skin); rect(p,8,0,8,8,hair); rect(p,16,0,8,8,skin)
    rect(p,0,8,32,2,hair); rect(p,24,8,8,6,hair)
    for x in (9,13): rect(p,x,12,2,1,c(255,255,255)); rect(p,x+(1 if x==9 else 0),12,1,1,c(40,60,50))
    rect(p,10,14,4,1,c(130,70,60))
    rect(p,16,16,24,16,suit); rect(p,22,20,4,6,shirt); rect(p,23,21,2,7,tie)
    rect(p,40,16,16,16,suit); rect(p,40,29,16,3,skin); rect(p,40,28,16,1,shirt)
    rect(p,0,16,16,16,suit); rect(p,0,29,16,3,shoes)
    if name=='banker':
        rect(p,0,32,6,9,tie); rect(p,8,32,6,3,c(240,200,70))
        rect(p,0,48,18,3,c(40,40,40)); rect(p,2,50,2,1,c(170,220,240)); rect(p,6,50,2,1,c(170,220,240))
    else:
        rect(p,0,32,40,11,c(35,30,35)); rect(p,0,44,32,11,c(45,38,45)); rect(p,0,53,32,2,c(150,30,30))
        rect(p,40,32,16,11,c(110,70,40)); rect(p,46,38,6,1,c(240,200,70))
        rect(p,9,11,2,1,c(60,30,20)); rect(p,13,11,2,1,c(60,30,20))
    png(f'assets/bankmod/textures/entity/{name}.png',64,64,p)
npc('banker',c(26,130,66),c(245,245,245),c(20,90,45),c(90,55,30),c(40,30,25))
npc('collector',c(48,44,52),c(200,200,200),c(170,30,30),c(30,25,25),c(20,20,20))
