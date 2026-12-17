from PIL import Image, ImageDraw, ImageFont
import math
S=2
FD='/usr/share/fonts/truetype/dejavu/'
BG='#120B0B';SURF='#1E1313';RED='#D62828';ACC='#FF6B6B';TEXT='#F6EFEF';MUTED='#B7A3A3';BORD='#3A2626'
def F(sz,b=False): return ImageFont.truetype(FD+('DejaVuSans-Bold.ttf' if b else 'DejaVuSans.ttf'),int(sz*S))
class C:
    def __init__(s,w,h,bg): s.im=Image.new('RGB',(w*S,h*S),bg); s.d=ImageDraw.Draw(s.im); s.w=w; s.h=h
    def rr(s,x,y,w,h,r,fill=None,outline=None,width=1): s.d.rounded_rectangle([x*S,y*S,(x+w)*S,(y+h)*S],r*S,fill=fill,outline=outline,width=int(width*S))
    def t(s,x,y,txt,sz,fill,b=False,a='la'): s.d.text((x*S,y*S),txt,font=F(sz,b),fill=fill,anchor=a)
    def tw(s,txt,sz,b=False): return F(sz,b).getlength(txt)/S
    def ln(s,pts,fill,w=1): s.d.line([(x*S,y*S) for x,y in pts],fill=fill,width=int(w*S),joint='curve')
    def arrow(s,pts,fill,w=3):
        s.ln(pts,fill,w); (x1,y1),(x2,y2)=pts[-2],pts[-1]; a=math.atan2(y2-y1,x2-x1); L=12
        p=[(x2,y2),(x2-L*math.cos(a-.4),y2-L*math.sin(a-.4)),(x2-L*math.cos(a+.4),y2-L*math.sin(a+.4))]
        s.d.polygon([(x*S,y*S) for x,y in p],fill=fill)
    def save(s,p): s.im.resize((s.w,s.h),Image.LANCZOS).save(p)
def logo(c,cx,cy,r,col,lw):
    for k in range(4):
        a=k*math.pi/4; c.ln([(cx-r*math.cos(a),cy-r*math.sin(a)),(cx+r*math.cos(a),cy+r*math.sin(a))],col,lw)
    for f in (1,.62,.3):
        pts=[(cx+r*f*math.cos(k*math.pi/4),cy+r*f*math.sin(k*math.pi/4)) for k in range(9)]; c.ln(pts,col,lw)
def wrap(c,txt,sz,b,mw):
    out=[];cur=''
    for w in txt.split():
        n=(cur+' '+w).strip()
        if c.tw(n,sz,b)<=mw: cur=n
        else: out.append(cur);cur=w
    out.append(cur);return out
def phone(c,ox,oy):
    c.rr(ox-12,oy-12,414,868,54,fill='#000000'); c.rr(ox,oy,390,844,42,fill=BG)
def btn(c,x,y,w,txt):
    c.rr(x,y,w,52,26,fill=RED); c.t(x+w/2,y+26,txt,16,'#FFFFFF',True,'mm')
def screen1(c,ox,oy):
    phone(c,ox,oy); y=oy+56
    logo(c,ox+35,y+22,15,ACC,1.3); c.t(ox+58,y+22,'Skyweb',20,TEXT,True,'lm')
    w=c.tw('Kenya',15)+14+8+12+14; x=ox+370-w
    c.rr(x,y,w,44,22,fill=SURF,outline=BORD); c.t(x+14,y+22,'Kenya',15,TEXT,False,'lm')
    cx=x+w-24; c.ln([(cx,y+20),(cx+4,y+24),(cx+8,y+20)],TEXT,1.6)
    y+=64; c.t(ox+20,y,'Good morning',30,TEXT,True); y+=40; c.t(ox+20,y,'Your last 24 hours',14,MUTED); y+=38
    x=ox+20
    for n,a in (('All',1),('Politics',0),('Business',0),('Finance',0)):
        w=c.tw(n,15,a)+32
        if a: c.rr(x,y,w,44,22,fill=RED); c.t(x+w/2,y+22,n,15,'#FFFFFF',True,'mm')
        else: c.rr(x,y,w,44,22,outline=BORD); c.t(x+w/2,y+22,n,15,TEXT,False,'mm')
        x+=w+8
    y+=64
    for lab,head,meta in (('POLITICS','Parliament committee reviews county funding proposals','Kenya · 2h ago'),('FINANCE','Markets open mixed as shilling holds steady','Kenya · 5h ago'),('MEDICINE','Health ministry shares update on disease surveillance','Africa · 9h ago')):
        L=wrap(c,head,17,True,314); h=18+15+8+22*len(L)+8+16+18
        c.rr(ox+20,y,350,h,16,fill=SURF); c.t(ox+38,y+18,lab,12,ACC,True)
        for i,l in enumerate(L): c.t(ox+38,y+41+22*i,l,17,TEXT,True)
        c.t(ox+38,y+41+22*len(L)+8,meta,13,MUTED); y+=h+20
def screen2(c,ox,oy):
    phone(c,ox,oy); y=oy+56; c.t(ox+20,y,'Choose a country',30,TEXT,True); y+=64
    c.t(ox+20,y,'Search',13,MUTED); y+=24
    c.rr(ox+20,y,350,48,14,fill=SURF,outline=BORD); c.t(ox+36,y+24,'Type a country',16,MUTED,False,'lm'); y+=68
    for i,n in enumerate(['Kenya','Nigeria','South Africa','United States','United Kingdom']):
        if i==0:
            c.rr(ox+20,y,350,52,14,fill=SURF,outline=ACC,width=1.5); c.ln([(ox+336,y+27),(ox+341,y+32),(ox+351,y+20)],ACC,2.2)
        else: c.rr(ox+20,y,350,52,14,fill=SURF,outline=BORD)
        c.t(ox+36,y+26,n,16,TEXT,False,'lm'); y+=60
    btn(c,ox+20,oy+844-28-52,350,'Show brief')
def screen3(c,ox,oy):
    phone(c,ox,oy); y=oy+56; c.t(ox+20,y+22,'←  Back',15,ACC,False,'lm'); y+=64
    c.t(ox+20,y,'POLITICS · KENYA',12,ACC,True); y+=26
    for l in wrap(c,'Parliament committee reviews county funding proposals',26,True,350): c.t(ox+20,y,l,26,TEXT,True); y+=34
    y+=14; c.rr(ox+20,y,350,300,16,fill=SURF); yy=y+18
    for head,body in (('What happened','A parliamentary committee reviewed proposals on how funds are shared with counties.'),('Why it matters','Counties depend on these funds to run health care and local services.'),('What to watch','More public hearings are expected before any final recommendation.')):
        c.t(ox+38,yy,head.upper(),11,ACC,True); yy+=20
        for l in wrap(c,body,15,False,314): c.t(ox+38,yy,l,15,TEXT); yy+=22
        yy+=14
    btn(c,ox+20,oy+844-28-52,350,'Read full story')
# 1 screens
c=C(1600,1060,'#F3EBEB'); c.t(800,50,'Skyweb app screens (sample content)',28,'#3A1F1F',True,'mm')
for i,(fn,cap) in enumerate(((screen1,'1  Morning brief'),(screen2,'2  Country filter'),(screen3,'3  Story summary'))):
    ox=100+505*i; fn(c,ox,100); c.t(ox+195,990,cap,22,'#3A1F1F',True,'mm')
c.save('screens.png')
# 2 brand
c=C(1600,640,'#F3EBEB'); c.rr(80,100,300,300,66,fill=BG); logo(c,230,250,110,ACC,3)
c.t(440,150,'Skyweb',72,'#3A1F1F',True); c.t(444,250,'Your world, briefed every morning.',28,'#6B4A4A')
c.t(444,300,'App icon, logo and colour palette',20,'#6B4A4A')
sw=[('#120B0B','Background'),('#1E1313','Card surface'),('#D62828','Primary'),('#FF6B6B','Accent'),('#F6EFEF','Main text'),('#B7A3A3','Secondary text'),('#3A2626','Borders')]
for i,(h,r) in enumerate(sw):
    x=75+i*210; c.rr(x,440,190,110,16,fill=h,outline='#C9B5B5',width=1.5); c.t(x,568,h.upper(),18,'#3A1F1F',True); c.t(x,596,r,16,'#6B4A4A')
c.save('brand.png')
# 3 architecture
c=C(1600,700,BG); c.t(40,50,'How Skyweb works',30,TEXT,True,'lm')
def box(x,y,w,h,title,l1,l2):
    c.rr(x,y,w,h,16,fill=SURF,outline=RED,width=2.5); sz=19
    while c.tw(title,sz,True)>w-28: sz-=1
    c.t(x+w/2,y+h*0.3,title,sz,TEXT,True,'mm'); c.t(x+w/2,y+h*0.58,l1,15,MUTED,False,'mm'); c.t(x+w/2,y+h*0.78,l2,15,MUTED,False,'mm')
bx=[25+i*320 for i in range(5)]; by=250
for x,(a,b,d) in zip(bx,[('News sources','RSS feeds, news APIs','markets, sports, health'),('Supabase Edge Functions','collect, clean, rank','TypeScript (Deno)'),('Claude API','three-line summaries','kept with source links'),('Supabase Postgres','stories, users, devices','row level security'),('Android app','Kotlin, Jetpack Compose','Room offline cache')]): box(x,by,270,150,a,b,d)
for i in range(4): c.arrow([(bx[i]+270,325),(bx[i+1],325)],ACC)
box(bx[1],70,270,90,'Supabase Cron','runs every 1 to 3 hours',''); c.arrow([(bx[1]+135,160),(bx[1]+135,250)],ACC)
box(bx[2],520,270,100,'Firebase Cloud Messaging','morning push notification','')
c.arrow([(bx[1]+135,400),(bx[1]+135,570),(bx[2],570)],ACC); c.arrow([(bx[2]+270,570),(bx[4]+135,570),(bx[4]+135,400)],ACC)
c.t(bx[3]+20,545,"sent at the reader's chosen time",15,MUTED)
c.save('architecture.png')
