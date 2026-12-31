"""Generate original Kitsue clay forms and the separate Android articulation layers.
Run from repo root with Python, Pillow and numpy. No network or input pictures."""
import numpy as np
from PIL import Image,ImageDraw,ImageFont,ImageFilter
from pathlib import Path
from functools import lru_cache
res=Path("apps/android/app/src/main/res")
dst=res/"drawable-nodpi"
d=Path("assets/brand/spark")
d.mkdir(parents=True,exist_ok=True)
N=2
def empty(w=400,h=400):return Image.new("RGBA",(w*N,h*N))
@lru_cache(None)
def clay(w,h,col="orange",p=2,tilt=0):
 y,x=np.mgrid[0:h*N,0:w*N].astype('float32')
 y=(y+.5)/(N*h)*2-1;x=(x+.5)/(N*w)*2-1
 u=(x+tilt*(y*y-.25))/(1+.085*y if tilt else 1)
 q=np.abs(u)**p+np.abs(y)**p
 z=np.maximum(0,1-q)**(1/p)
 X=np.sign(u)*abs(u)**(p-1);Y=np.sign(y)*abs(y)**(p-1);Z=z**(p-1)
 ll=np.sqrt(X*X+Y*Y+Z*Z);X/=ll;Y/=ll;Z/=ll
 key=np.clip(-X*.47-Y*.66+Z*.61,-1,1)
 RGB={"orange":[[129,39,7],[209,60,8],[245,92,17],[255,134,40],[255,182,85]],"mint":[[3,41,42],[6,84,86],[18,134,134],[61,183,163],[148,232,205]],"eye":[[2,20,24],[10,40,43],[12,49,54],[23,67,71],[58,99,99]],"gold":[[151,68,10],[178,84,14],[240,151,33],[255,191,58],[255,238,147]],"cream":[[175,135,100],[226,192,147],[246,225,176],[255,241,209],[255,253,242]]}[col]
 rgb=np.stack([np.interp(key,[-.88,-.27,.14,.61,1],v) for v in zip(*RGB)],-1)
 spec=np.maximum(0,-.34*X-.52*Y+.786*Z)**25
 rim=(1-Z.clip(0,1))**3
 rgb+=(spec*45+rim*36)[...,None]
 rgb+=np.random.default_rng(90).normal(0,1.05,key.shape)[...,None]
 return Image.fromarray(np.dstack([rgb.clip(0,255),np.clip((1-q)*min(w,h)*N/3,0,1)*255]).astype('uint8'))
def put(im,t,x,y,angle=0):
 if angle:t=t.rotate(angle,Image.Resampling.BICUBIC,expand=True)
 im.alpha_composite(t,(round(N*x-t.width/2),round(N*y-t.height/2)))
def spot(im,x,y,w,h,c,blur=0):
 q=Image.new("RGBA",im.size)
 ImageDraw.Draw(q).ellipse(((x-w/2)*N,(y-h/2)*N,(x+w/2)*N,(y+h/2)*N),fill=c)
 im.alpha_composite(q.filter(ImageFilter.GaussianBlur(blur*N)) if blur else q)
def tuft(im,v):
 if v==0:
  for i in (-1,1):
   put(im,clay(15,55,'mint',2.7),200+i*23,76,22*i)
   put(im,clay(26,26,'gold'),200+i*34,51)
 elif v==1:
  put(im,clay(42,70,'mint',2.15,.10),181,80,33)
  put(im,clay(43,84,'mint',2.22,-.08),221,73,-31)
  for i in (0,1):
   put(im,clay(9,29,'cream',3),172+58*i,66-8*i,33-64*i)
 else:
  for j in (-1,1):
   put(im,clay(59,96,'orange',2.4),200+j*73,118,-j*23)
def mainbody(v=1):
 im=empty();tuft(im,v)
 put(im,clay(252,236,'orange',[3.45,2.42,2.04][v],[.012,-.031,.0][v]),200,207)
 if v==0:put(im,clay(210,132,'eye',3.1),200,202)
 for i in (-1,1):
  x=200+i*83
  spot(im,x,238,35,19,(233,46,16,170),6)
  for j in (-1,0,1):spot(im,x+j*7,236+abs(j)*3,3.6,3.6,(255,229,152,214))
 if v==1:
  for xx,yy in [(164,131),(153,140),(179,128)]:spot(im,xx,yy,6,6,(255,231,166,170))
 return im
def eye():
 im=empty(52,66)
 put(im,clay(50,63,'orange',2.5),26,33)
 put(im,clay(44,56,'eye',2.25),26,33)
 spot(im,25,38,34,41,'#062125');spot(im,19,21,13,14,'white');spot(im,32,34,5,5,'#d9fffd')
 return im
def save(im,name):
 im.save(dst/('spark_'+name+'.webp'),lossless=True,method=5)
body=mainbody()
hand=clay(51,88,'orange',2.25,-.03)
foot=clay(71,46,'orange',2.45)
pupil=eye()
save(body,'body');save(hand,'hand');save(foot,'foot');save(pupil,'eye')
def avatar(v=1,mood='wave',head=False,yaw=0):
 im=empty()
 if not head:
  spot(im,204,353,234,22,(103,54,15,75),10)
  for side in (-1,1):
   put(im,foot,200+side*57,330,side*8)
   if side==1 and mood in ('wave','success'):
    put(im,hand,342,197,-26)
    for j in range(3):put(im,clay(20,41),339+j*14,169-7*(j%2),-10-j*16)
   else:put(im,hand,200+side*122,261,side*26)
 put(im,body if v==1 else mainbody(v),200,200)
 draw=ImageDraw.Draw(im)
 def arc(x,y,w,h,lo,hi,width,fill):
  draw.arc(((x-w/2)*N,(y-h/2)*N,(x+w/2)*N,(y+h/2)*N),lo,hi,fill,width*N)
 for side in (-1,1):
  x=200+side*(50-abs(yaw)*.29)+yaw
  if x<90 or x>305:continue
  if mood in ('happy','success','blink') or v==0:arc(x,212,37,33,190,350,8,'#ecfdf5' if v==0 else '#173036')
  else:
   w=int(52*(1-max(0,side*yaw)/120)*N);put(im,pupil.resize((w,66*N)),x,204 if mood!='focus' else 211)
  if mood in ('focus','unsure','curious'):
   put(im,clay(29,8,'eye'),x,165-(8 if side==1 and mood=='curious' else 0),side*(19 if mood=='focus' else -16))
 x=200+yaw
 if mood in ('unsure','curious'):spot(im,x,230,16,20,'#452316')
 elif mood in ('wave','happy','success'):
  spot(im,x,232,42,32,'#532219');spot(im,x,239,28,14,'#ff8666')
 else:arc(x,220,39,30,10,170,6,'#492b21')
 return im
def font(size):
 f=ImageFont.truetype(str(res/'font/geist.ttf'),size*N)
 f.set_variation_by_axes([690]);return f
def sheet(name,items,cols,w=326,h=360):
 im=Image.new('RGB',(cols*w*N,((len(items)+cols-1)//cols)*h*N),'#f7faf7')
 draw=ImageDraw.Draw(im)
 for i,(img,label) in enumerate(items):
  x=(i%cols*w+w//2)*N;y=(i//cols*h)*N
  img=img.resize((w*N,w*N),Image.Resampling.LANCZOS)
  im.paste(img,(x-w*N//2,y),img)
  draw.text((x,y+(h-22)*N),label,font=font(17),fill='#103f43',anchor='mm')
 im.resize((im.width*3//4,im.height*3//4),Image.Resampling.LANCZOS).save(d/(name+'.webp'),quality=91)
sheet('candidates',[(avatar(i),a) for i,a in enumerate(['01   Relay','02   Pip','03   Scout'])],3)
sheet('expressions',[(avatar(mood=m),m.capitalize()) for m in ['neutral','wave','curious','focus','unsure','happy','blink','success']]+[(avatar(mood='neutral',yaw=31),'Three-quarter')],3,260,292)
logo=avatar(head=True)
logo.save(d/'face.png')
avatar().save(d/'wave.png')
def brand(size):
 im=Image.new('RGBA',(size,size))
 s=round(size*.84)
 im.alpha_composite(logo.resize((s,s),Image.Resampling.LANCZOS),((size-s)//2,round(size*.112)))
 return im
brand(432).save(dst/'spark_foreground.png')
for theme,bg,fg in [('dark','#103f43','#fcfdfb'),('light','#fcfdfb','#182522')]:
 im=Image.new('RGBA',(1000,350),bg);put(im,logo.resize((380,380)),93,95)
 ImageDraw.Draw(im).text((328,174),'kitsue',font=font(104),fill=fg,anchor='lm')
 im.save(d/('lockup-'+theme+'.png'))
legacy=res/'mipmap-nodpi'
legacy.mkdir(exist_ok=True)
im=Image.new("RGBA",(192,192),"#f9f8ef");im.alpha_composite(logo.resize((210,210)),(-9,0))
im.save(legacy/'launcher.png')
