# As katanas do dono do mod (jar 3.4.0): Fogo, Raio, Água, Vento e Sangue e as fusões delas.
# A lâmina vinha torta, um pixel para o lado a cada trecho; aqui ela fica reta. Usado por armas3d.py
import zipfile,io
KZ=zipfile.ZipFile(P+'arte/katanas_3_4.zip');KATANA={n[7:-4] for n in KZ.namelist() if n.startswith('malhas/')}
KP=.215*2**.5;_K2=2**-.5;_kf={}
def katana(n):
    """devolve (quads, textura, frente em pixels) da katana já reta"""
    if n in _kf:return _kf[n]
    b=KZ.read(f'malhas/{n}.bin');m=struct.unpack('>i',b[4:8])[0]
    d=np.frombuffer(b[8:],dtype=np.dtype([('q','>i2',20),('n','i1',3)]),count=m);q=d['q'].astype(float).reshape(m,4,5);N=d['n']/127.
    q[...,:3]/=800;q[...,3:]/=8192;tx=Image.open(io.BytesIO(KZ.read(f'texturas/{n}.png'))).convert('RGBA')
    x,y=(q[...,0]-q[...,1])*_K2/KP,(q[...,0]+q[...,1])*_K2/KP;y0=y.min();x0=np.round(x.min())-x.min();y=np.round(y-y0);x=np.round(x+x0)-x0;q[...,0],q[...,1]=x,y;H=int(round(y.max()))
    f=[(a[:,0].min(),a[:,0].max(),a[:,1].min(),a[:,1].max()) for a,k in zip(q,N) if k[2]>.5]
    def corpo(r):
        """trecho cheio que passa pelo meio da arma nesta linha"""
        s=sorted((a,b) for a,b,c,e in f if c<r+.5<e);u=[]
        for a,b in s:
            if u and a<=u[-1][1]+.1:u[-1][1]=max(u[-1][1],b)
            else:u.append([a,b])
        return max(u,key=lambda t:(t[1]-t[0])-abs(t[0]+t[1])*.25)
    C=[corpo(r) for r in range(H)];g=max(range(12,40),key=lambda r:C[r][1]-C[r][0]);g=max(r for r in range(12,40) if C[r][1]-C[r][0]>=C[g][1]-C[g][0]-.2)
    ini=g+6;base=C[ini][1];off=[0]*(H+2)
    for r in range(ini,H):off[r]=max(off[r-1],round(C[r][1]-base))
    off[H]=off[H+1]=off[H-1];cortes=[r for r in range(1,H) if off[r]!=off[r-1]]
    R=[];M_=[];solto=[]
    for a,k in zip(q,N):
        pedacos=[a];X0,X1,Y0,Y1=a[:,0].min(),a[:,0].max(),a[:,1].min(),a[:,1].max();r=min(H-1,int((Y0+Y1)/2-.01 if Y1>Y0 else Y0-(.5 if k[1]+k[0]>0 else -.5)))
        caco=r>g+2 and (X0>C[r][1]+.5 or X1<C[r][0]-.5) # brasa ou gota solta no ar: não acompanha a lâmina
        rabo=r<=6 and X0>C[8][1]+.5
        if not caco and Y1-Y0>.5:
            for c in cortes:
                novos=[]
                for p in pedacos:
                    l,h=p[:,1].min(),p[:,1].max()
                    if l+.05<c<h-.05:
                        for lo,hi in((l,c),(c,h)):
                            z=p.copy()
                            for i in range(4):
                                j=min((j for j in range(4) if abs(p[j,1]-p[i,1])>.1),key=lambda j:np.abs(p[j,[0,2]]-p[i,[0,2]]).sum());alvo=min(max(p[i,1],lo),hi)
                                t=(alvo-p[i,1])/(p[j,1]-p[i,1]);z[i]=p[i]+(p[j]-p[i])*t
                            novos.append(z)
                    else:novos.append(p)
                pedacos=novos
        for p in pedacos:
            p=p.copy();l,h=p[:,1].min(),p[:,1].max();s=int(max(0,min(H,(l+h)/2-.01 if h>l+.1 else l-(.5 if k[0]+k[1]>0 else -.5))))
            if not caco:p[:,0]-=off[s]
            R.append(p);M_.append(k);solto.append(caco or rabo)
    q=np.array(R);W0=int(np.floor(q[...,0].min()));L=int(np.ceil(q[...,0].max()))-W0;im=np.zeros((H,L,4),'uint8');zb=np.full((H,L),-1e9);T=np.asarray(tx)
    for p,k,s in zip(q,M_,solto):
        if k[2]<.5 or s:continue
        for r in range(int(round(p[:,1].min())),int(round(p[:,1].max()))):
            for c in range(int(round(p[:,0].min()))-W0,int(round(p[:,0].max()))-W0):
                tt_=[(r+.5-p[:,1].min())/np.ptp(p[:,1]),(c+W0+.5-p[:,0].min())/np.ptp(p[:,0])];a=min(range(4),key=lambda i:p[i,0]+p[i,1]);d_=min((i for i in range(4) if abs(p[i,0]-p[a,0])>.1 and abs(p[i,1]-p[a,1])<.1));e_=min((i for i in range(4) if abs(p[i,1]-p[a,1])>.1 and abs(p[i,0]-p[a,0])<.1))
                uv=p[a,3:]+(p[d_,3:]-p[a,3:])*tt_[1]+(p[e_,3:]-p[a,3:])*tt_[0]
                cor=T[min(T.shape[0]-1,int(uv[1]*T.shape[0])),min(T.shape[1]-1,int(uv[0]*T.shape[1]))]
                if cor[3]>40 and p[0,2]>zb[H-1-r,c]:im[H-1-r,c]=(*cor[:3],255);zb[H-1-r,c]=p[0,2]
    q[...,1]+=y0;x,y=q[...,0]*KP,q[...,1]*KP;q[...,0],q[...,1]=(x+y)*_K2,(y-x)*_K2
    im=im[:,np.flatnonzero(im[...,3].any(0)).min():np.flatnonzero(im[...,3].any(0)).max()+1]
    _kf[n]=np.concatenate([q.reshape(len(q),20),np.array(M_)],1).tolist(),tx,im;return _kf[n]
def katana_frente(n,cabe=61,altura=None):
    """frente para o ícone; se passar do quadro, encurta tirando linhas do meio da lâmina, sem borrar"""
    im=katana(n)[2]
    while (im.shape[0]>altura if altura else (im.shape[0]+im.shape[1]*.55)/2**.5+1.5>cabe):
        h=im.shape[0];im=np.delete(im,range(int(h*.3),int(h*.3)+1),0) if h%2 else np.delete(im,int(h*.42),0)
    return Image.fromarray(im)
