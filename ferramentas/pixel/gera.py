# 6.8: grava malhas, texturas e ícones das espadas em pixel. Uso: python3 ferramentas/pixel/gera.py
import os,re,sys
sys.dont_write_bytecode=True
from armas import *
AS=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../src/main/resources/assets/swordmasters/');PX=.3
item=lambda d,k=1:(lambda x,y,z:((x-PX)*k+d,(y-PX)*k+d,z*k+8))
def grava_arma(alvo,p,ponha,costas=None):
    q=p.alt;assert not(q[0].any() or q[-1].any() or q[:,0].any() or q[:,-1].any()),'saiu do quadro: '+alvo
    Q=p.malha(PX,ponha,costas);assert 100<=len(Q)<=4400,(alvo,len(Q));grava(AS+f'malhas/{alvo}.bin',Q);p.imagem().save(AS+f"textures/arma/{alvo.split('/')[1]}.png",optimize=True);return len(Q)
def icone(i,p,b=0,tam=None):p.icone(tam,b,i).save(AS+f'textures/item/{i}.png',optimize=True)
LONGAS=dict(vazio=1.3,wither=.6,astral=.6);desvio=lambda e:LONGAS.get(e,-.23)
def espadas():
    feitas={}
    for f in sorted(os.listdir(AS+'textures/item')):
        m=re.fullmatch(r'(espada_([a-z]+)(?:_([1-5]))?(?:_([a-z]+))?)\.png',f)
        if not m:continue
        i,e,k,b=m.groups();k=int(k or 1);tri=b=='trindade';alvo=f'{e}_{k}' if not b else f"f_{e}_{'fogo' if tri else b}"
        if alvo not in feitas:feitas[alvo]=espada(e,5 if b else k,'vento' if tri else b,'sangue' if tri else None);grava_arma('espada/'+alvo,feitas[alvo],item(desvio(e),.86 if e in LONGAS else 1))
        icone(i,feitas[alvo],{4:1,5:2}.get(k,0),80 if e in LONGAS else 64)
    faltam={x[:-4] for x in os.listdir(AS+'malhas/espada')}-set(feitas);print(len(feitas),'espadas; sem refazer:',faltam or 'nenhuma')
def reliquias():
    for i in RELIQUIAS:p=reliquia(i);grava_arma('arma/'+i,p,item(*((1.3,.86) if i=="foice_estelar" else (-.23,))));icone(i,p,2,80 if i=='foice_estelar' else 64)
if __name__=='__main__':espadas();reliquias()
