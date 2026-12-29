# 6.8: grava os modelos da mão (solido.py) e os ícones em pixel (armas.py) das espadas. Uso: python3 ferramentas/pixel/gera.py
import os,re,sys
sys.dont_write_bytecode=True
from armas import *
from solido import espada3,reliquia3
AS=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../src/main/resources/assets/swordmasters/');PX=.3
def item(d,k=1):r=PX*2**.5*k;return lambda s,u,z:((s+u)*PX*k+d,(s-u)*PX*k+d,z*r+8) # na diagonal do item
def grava_arma(alvo,p,ponha):
    Q,im=p.pronto(ponha);assert 100<=len(Q)<=4400,(alvo,len(Q));grava(AS+f'malhas/{alvo}.bin',Q);im.save(AS+f"textures/arma/{alvo.split('/')[1]}.png",optimize=True)
def icone(i,p,b=0,tam=None):p.icone(tam,b,i).save(AS+f'textures/item/{i}.png',optimize=True)
LONGAS=dict(vazio=1.3,wither=.6,astral=.6);desvio=lambda e:LONGAS.get(e,-.23)
def espadas():
    feitas={}
    for f in sorted(os.listdir(AS+'textures/item')):
        m=re.fullmatch(r'(espada_([a-z]+)(?:_([1-5]))?(?:_([a-z]+))?)\.png',f)
        if not m:continue
        i,e,k,b=m.groups();k=int(k or 1);tri=b=='trindade';alvo=f'{e}_{k}' if not b else f"f_{e}_{'fogo' if tri else b}"
        if alvo not in feitas:q=(e,5 if b else k,'vento' if tri else b,'sangue' if tri else None);feitas[alvo]=espada(*q);grava_arma('espada/'+alvo,espada3(*q),item(desvio(e),.86 if e in LONGAS else 1))
        icone(i,feitas[alvo],{4:1,5:2}.get(k,0),80 if e in LONGAS else 64)
    faltam={x[:-4] for x in os.listdir(AS+'malhas/espada')}-set(feitas);print(len(feitas),'espadas; sem refazer:',faltam or 'nenhuma')
def reliquias():
    for i in RELIQUIAS:p=reliquia(i);grava_arma('arma/'+i,reliquia3(i),item(*((1.3,.86) if i=="foice_estelar" else (-.23,))));icone(i,p,2,80 if i=='foice_estelar' else 64)
if __name__=='__main__':espadas();reliquias()
