#!/usr/bin/env python3
# 6.8: grava todas as armas novas no mod (malhas, texturas e ícones). Roda sozinho, sem a addon: python3 ferramentas/armas68.py
# Também é chamado no fim de porta.py. Precisa de numpy, numba, pillow, shapely e mapbox_earcut.
import os,sys,re,json,struct
from multiprocessing import Pool
import numpy as np
from PIL import Image
AQUI=os.path.dirname(os.path.abspath(__file__));sys.dont_write_bytecode=True;sys.path.insert(0,AQUI+'/forja')
import arsenal as A
A.ENCORPA=True
AS=AQUI+'/../src/main/resources/assets/swordmasters/'
ELS=list(A.ADG)
def compacta(nome,Q,ac):
    """um osso só, em números inteiros: posição em 1/800 de pixel, textura em 1/8192 e, no fim, quantos quads acendem"""
    Q=np.array(Q);k=np.where(np.arange(20)%5<3,800,8192);d=np.zeros(len(Q),np.dtype([('v','>i2',20),('n','i1',3)]));d['v']=np.round(Q[:,:20]*k);d['n']=np.round(Q[:,20:]*127)
    open(AS+f'malhas/{nome}.bin','wb').write(struct.pack('>ii',-1,len(Q))+d.tobytes()+struct.pack('>i',ac))
def grava(x):
    malha,tex,e,n,par,icones=x
    if malha:q,im,ac=A.no_jogo(e,n,par);compacta(malha,q,ac);im.convert('RGB').save(AS+f'textures/{tex if "/" in tex else "arma/"+tex}.png',optimize=True)
    for nome,br in icones:A.icone('lua_vitrine' if e=='lua_errante' else e,n,par,br,nome).save(AS+f'textures/item/{nome}.png',optimize=True)
    return len(q) if malha else 0
def lista():
    itens=sorted(f[:-5] for f in os.listdir(AS+'models/item'));L={}
    for i in itens:
        s=re.fullmatch(r'espada_([a-z]+)(?:_([1-5]))?(?:_([a-z]+))?',i)
        if not s or s[1] not in ELS:continue
        e,k,par=s[1],int(s[2] or 1),s[3];par='fogo' if par=='trindade' else par;alvo=f'{e}_{k}' if par is None else f'f_{e}_{par}'
        L.setdefault(alvo,(f'espada/{alvo}',alvo,e,k if par is None else 5,par,[]))[5].append((i,{4:1,5:2}.get(k,0)))
    for f in os.listdir(AS+'malhas/espada'):
        a=f[:-4]
        if a not in L:s=a.split('_');L[a]=(f'espada/{a}',a,s[1],5,s[2],[]) if s[0]=='f' else (f'espada/{a}',a,s[0],int(s[1]),None,[])
    for t in('adaga','martelo','cajado','arco','escudo'):
        for e in ELS:
            for v in(1,2):i=f'{t}_{e}'+('_2' if v==2 else '');L[i]=(f'arma/{i}',i,t,v,e,[(i,0)])
    for i,t in(('martelo_guerra','guerra'),('kunai_sombria','kunai'),('maca_sagrada','maca'),('ceifa_rubra','ceifa'),('vendaval','vendaval')):
        for v in(1,2,3,4):k=i+(f'_{v}' if v>1 else '');L[k]=(f'arma/{k}',k,t,v,'vento',[(k,0)])
    for v in(1,2,3,4):L[f'orbe{v}']=(f'arma/lamina_orbe_{v}',f'lamina_orbe_{v}','orbita',v,'gelo',[])
    for i in('lamina_brasas','lamina_primordial','lamina_partida','oitava_lamina','juramento','quebra_eras','foice_estelar','presa_hidra'):L[i]=(f'arma/{i}',i,i,5,None,[(i,2)])
    for k in range(1,8):i='lua_errante'+(f'_{k}' if k<7 else '');L[i]=(f'arma/{i}',i,'lua_errante',k,None,[(i,(0,0,0,1,2,3,4)[k-1])])
    for a,x in list(L.items()): # cada katana tem a sua bainha
        if x[0].startswith('espada/') and x[2] in A.KAT:L['b_'+a]=(f'bainha/{a}',f'bainha/{a}','bainha_'+x[2],x[3],x[4],[])
    return list(L.values())
def trindade():
    for e in('fogo','vento','sangue'): # as três katanas cruzadas, com a escolhida na frente
        o=Image.new('RGBA',(64,64))
        for n,q in enumerate([q for q in('vento','sangue','fogo') if q!=e]+[e]):o.alpha_composite(A.icone(q,5,rola=(38,-2,-45)[n]))
        o.save(AS+f'textures/item/trindade_{e}.png')
def principal():
    L=lista()
    for d in('malhas/bainha','textures/bainha'):os.makedirs(AS+d,exist_ok=True)
    with Pool() as p:n=p.map(grava,L,4)
    trindade();c=json.load(open(AS+'cordas.json'))
    for e in ELS:
        for s,h in(('',8.84),('_2',9.86)):c[f'arco_{e}{s}']=[1.36,-h,h,c[f'arco_{e}{s}'][3]]
    json.dump(c,open(AS+'cordas.json','w'),separators=(',',':'));print(len(L),'armas,',sum(n)//len(n),'faces em média, a maior com',max(n))
if __name__=='__main__':principal()
