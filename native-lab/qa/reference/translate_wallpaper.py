#!/usr/bin/env python3
"""Translate ONLY H37's bounded, deterministic wallpaper math to Kotlin.
The grammar deliberately rejects unsupported JS constructs. No evaluation, network,
Java bridge, arbitrary script engine, or user-controlled input in the APK.
"""
import re, sys, pathlib, json, hashlib
source=pathlib.Path(sys.argv[1]).read_text()
start=source.index('    function fillSkyGradient(')
end=source.index('        return bmp;', source.index('    function paintThemeWallpaper('))
section=source[start:end]+'    }\n'
original_section=section
head_start=section.index('    function paintThemeWallpaper(')
setup_end=section.index('        var p = new Paint',head_start)
section=section[:head_start]+'    function paintThemeWallpaper(themeKey, v, w, h, cv) {\n'+section[setup_end:]
token_re=re.compile(r'\s+|//[^\n]*|/\*[\s\S]*?\*/|"(?:[^"\\]|\\.)*"|\d+(?:\.\d*)?(?:[eE][+-]?\d+)?|[A-Za-z_$][\w$]*|===|!==|\+\+|--|\+=|-=|<=|>=|&&|\|\||[{}()\[\],.;?:+*/%<>!=|\-]')
t=[]; pos=0
while pos<len(section):
 m=token_re.match(section,pos)
 if not m:raise ValueError(('unknown token',section[pos:pos+60]))
 x=m.group();pos=m.end()
 if not x.isspace() and not x.startswith('//') and not x.startswith('/*'): t.append(x)
t.append('<eof>')
class Parser:
 def __init__(self): self.i=0
 def peek(self):return t[self.i]
 def take(self,x=None):
  a=t[self.i]
  if x is not None and x!=a:raise ValueError(('expected',x,'got',a,t[max(0,self.i-9):self.i+12]))
  self.i+=1;return a
 def accept(self,x):
  if self.peek()==x:self.take();return True
  return False
 def name(self):
  a=self.take()
  if not re.fullmatch(r'[A-Za-z_$][\w$]*',a):raise ValueError(('name',a))
  return a
 def args(self,stop):
  out=[]
  if self.peek()!=stop:
   while True:
    out.append(self.expr())
    if not self.accept(','):break
  self.take(stop);return out
 def atom(self):
  x=self.take()
  if x in ('!','-','+'): return ('un',x,self.expr(13))
  if x=='new':
   name=self.name(); self.take('('); return ('new',name,self.args(')'))
  if x=='(':
   n=self.expr();self.take(')');return n
  if x=='[':return ('arr',self.args(']'))
  if x=='{':
   pairs=[]
   if self.peek()!='}':
    while True:
     k=self.name();self.take(':');pairs.append((k,self.expr()))
     if not self.accept(','):break
   self.take('}');return ('obj',pairs)
  if x[0]=='"':return ('str',x)
  if x in ('true','false','null'):return ('lit',x)
  if x[0].isdigit():return ('num',x)
  if re.fullmatch(r'[A-Za-z_$][\w$]*',x):return ('id',x)
  raise ValueError(('atom',x))
 def expr(self,low=0):
  n=self.atom()
  while True:
   op=self.peek()
   if op=='.':
    self.take();n=('member',n,self.name());continue
   if op=='[':
    self.take();i=self.expr();self.take(']');n=('index',n,i);continue
   if op=='(':
    self.take();n=('call',n,self.args(')'));continue
   if op in ('++','--'):
    self.take();n=('post',op,n);continue
   if op=='?' and low<=2:
    self.take();a=self.expr();self.take(':');b=self.expr(2);n=('tern',n,a,b);continue
   p={'=':1,'+=':1,'-=':1,'||':3,'&&':4,'|':5,'===':6,'!==':6,'<':7,'>':7,'<=':7,'>=':7,'+':9,'-':9,'*':10,'/':10,'%':10}.get(op,-1)
   if p<low:break
   self.take();n=('bin',op,n,self.expr(p if p==1 else p+1))
  return n
 def decl(self):
  self.take('var');out=[]
  while True:
   k=self.name();self.take('=');e=self.expr();out.append((k,e))
   if not self.accept(','):break
  return ('var',out)
 def block(self):
  self.take('{');out=[]
  while self.peek()!='}':out.append(self.stmt())
  self.take('}');return ('block',out)
 def stmt(self):
  x=self.peek()
  if x=='{':return self.block()
  if x=='var':
   a=self.decl();self.take(';');return a
  if x=='if':
   self.take();self.take('(');c=self.expr();self.take(')');a=self.stmt();b=self.stmt() if self.accept('else') else None
   return ('if',c,a,b)
  if x=='for':
   self.take();self.take('(');ini=self.decl();self.take(';');c=self.expr();self.take(';');inc=self.expr();self.take(')');b=self.stmt()
   return ('for',ini,c,inc,b)
  if x==';':self.take();return ('empty',)
  e=self.expr();self.take(';');return ('expr',e)
 def functions(self):
  out=[]
  while self.peek()!='<eof>':
   self.take('function');n=self.name();self.take('(');a=[]
   if self.peek()!=')':
    while True:
     a.append(self.name())
     if not self.accept(','):break
   self.take(')');out.append((n,a,self.block()))
  return out
p=Parser()
funcs=p.functions()
assert len(funcs)==15,[x[0] for x in funcs]
def kval(x):
 kind=x[0]
 if kind in ('str','lit','id'):return x[1]
 if kind=='num':
  s=x[1]
  return s if ('.' in s or 'e' in s.lower()) else s+'.0'
 if kind=='arr':
  if not x[1]:raise ValueError('untyped empty list')
  return 'listOf('+', '.join(map(kval,x[1]))+')'
 if kind=='obj':return 'Stalk('+', '.join(f'{k} = {kval(v)}' for k,v in x[1])+')'
 if kind=='member':
  o,k=x[1:]
  if o==('id','Math'):
   return {'PI':'PI','round':'jsRound','sin':'sin','cos':'cos','abs':'abs','pow':'jsPow','min':'min','max':'max'}[k]
  if o==('id','Paint'):return 'BgPaint.'+k
  if o==('id','BlurMaskFilter'):return 'BgBlur.'+k
  if k=='length':return f'{kval(o)}.size.toDouble()'
  if k=='push':return f'{kval(o)}.add'
  return f'{kval(o)}.{k}'
 if kind=='index':return f'{kval(x[1])}[({kval(x[2])}).toInt()]'
 if kind in ('call','new'):
  o=x[1];a=x[2]
  if kind=='new':
   n={'Paint':'BgPaint','Path':'BgPath','RectF':'BgRect','BlurMaskFilter':'BgBlur'}.get(o)
   if n is None:raise ValueError(('unexpected constructor',o))
  else:n=kval(o)
  return f'{n}('+', '.join(map(kval,a))+')'
 if kind=='un':
  return f'(!truthy({kval(x[2])}))' if x[1]=='!' else f'({x[1]}{kval(x[2])})'
 if kind=='post':return f'{kval(x[2])} {"+=" if x[1]=="++" else "-="} 1.0'
 if kind=='tern':return f'(if (truthy({kval(x[1])})) {kval(x[2])} else {kval(x[3])})'
 if kind=='bin':
  op,a,b=x[1:];a,b=kval(a),kval(b)
  if op in ('=','+=','-='):return f'{a} {op} {b}'
  if op=='&&':return f'(truthy({a}) && truthy({b}))'
  if op=='||':return f'(if (truthy({a})) {a} else {b})'
  op={'===':'==','!==':'!=','|':'or'}.get(op,op)
  return f'({a} {op} {b})'
 raise ValueError(x)
def body(s,n):
 return '\n'.join(stmt(x,n) for x in (s[1] if s[0]=='block' else [s]))
def stmt(s,n=1):
 pad='    '*n;k=s[0]
 if k=='var':
  o=[]
  for key,e in s[1]:
   if e[0]=='arr' and not e[1]:
    v='mutableListOf<List<Double>>()' if key in ('pts','nodes') else 'mutableListOf<Double>()'
   else:v=kval(e)
   o.append(pad+'var '+key+' = '+v)
  return '\n'.join(o)
 if k=='expr':return pad+kval(s[1])
 if k=='if':
  c,a,b=s[1:];out=pad+'if (truthy('+kval(c)+')) {\n'+body(a,n+1)+'\n'+pad+'}'
  if b:out+=' else {\n'+body(b,n+1)+'\n'+pad+'}'
  return out
 if k=='for':
  i,c,inc,b=s[1:]
  return pad+'run {\n'+stmt(i,n+1)+'\n'+'    '*(n+1)+'while (truthy('+kval(c)+')) {\n'+body(b,n+2)+'\n'+'    '*(n+2)+kval(inc)+'\n'+'    '*(n+1)+'}\n'+pad+'}'
 if k=='block':return pad+'run {\n'+body(s,n+1)+'\n'+pad+'}'
 if k=='empty':return ''
 raise ValueError(s)
strs={'hex','hexA','hexB','hexBottom','hexTop','hexBot','topHex','botHex','highlightHex','ridgeHex','mistHex','lineHex','fillHexA','fillHexB','lightHex','shadowHex','branchHex','blossomHex','coreHex','mode','themeKey'}
special={'cv':'BgCanvas','hexArr':'List<String?>','posArr':'List<Double>','jagged':'Boolean'}
defaults={'slantX':' = 0.0','midStop':' = 0.48','yMaxRatio':' = 0.78','ridgeHex':' = null','mistHex':' = null'}
def param(x):
 return x+': '+special.get(x,'String?' if x in strs else 'Double')+defaults.get(x,'')
out=['package top.jianpushibie.hymnstudio.nativeqa','', 'import kotlin.math.*','', '// Deterministic native Kotlin generated from locked H37 artwork math; no JS runtime.', '// Source function section SHA-256: '+hashlib.sha256(original_section.encode()).hexdigest(), 'internal object H37WallpaperProgram {']
# Main's Android Bitmap setup + bitwise normalization are replaced by external canvas and
# validated variant (one of 0..7), preserving all 48 branches.
for name,args,b in funcs:
 out.append(('    fun ' if name=='paintThemeWallpaper' else '    private fun ')+name+'('+', '.join(map(param,args))+') {')
 out.append(body(b,2));out.append('    }')
out.append('}')
print('\n'.join(out))
