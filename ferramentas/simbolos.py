# Desenha os símbolos das magias, habilidades, passivas e elementos (tudo original, em vetor -> pixel art)
import subprocess,os,io,sys,math
from PIL import Image
AQUI=os.path.dirname(os.path.abspath(__file__))+'/../'
SAI=AQUI+'src/main/resources/assets/swordmasters/textures/'
P=lambda d,f='c':f'<path d="{d}" fill="{{{f}}}"/>'
L=lambda d,w=2.4,s='c':f'<path d="{d}" fill="none" stroke="{{{s}}}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
C=lambda x,y,r,f='c':f'<circle cx="{x}" cy="{y}" r="{r}" fill="{{{f}}}"/>'
A=lambda x,y,r,w=2,s='c':f'<circle cx="{x}" cy="{y}" r="{r}" fill="none" stroke="{{{s}}}" stroke-width="{w}"/>'
G=lambda t,*q:f'<g transform="{t}">'+''.join(q)+'</g>'
em=lambda x,y,e,*q:G(f'translate({x} {y}) scale({e}) translate(-16 -16)',*q)
gira=lambda g,*q:G(f'rotate({g} 16 16)',*q)
espada=P('M16 2 L19 6 V19 H13 V6Z','l')+P('M16 2 L19 6 V19 H16Z')+P('M9 19 H23 V22 H9Z','d')+P('M14.5 22 H17.5 V28 H14.5Z','d')+C(16,29,2.2,'l')
adaga=P('M16 4 L19.5 10 L18 19 H14 L12.5 10Z','l')+P('M16 4 L19.5 10 L18 19 H16Z')+P('M11 19 H21 V21.5 H11Z','d')+P('M14.7 21.5 H17.3 V28 H14.7Z','d')
chama=P('M16 3 C19 9 25 12 25 20 A9 9 0 0 1 7 20 C7 15 11 14 11 9 C14 10 15 7 16 3Z')+P('M16 14 C18 18 21 19 21 23 A5 5 0 0 1 11 23 C11 20 15 19 16 14Z','l')+C(16,24,2.4,'w')
gota=P('M16 3 C21 11 25 15 25 20 A9 9 0 0 1 7 20 C7 15 11 11 16 3Z')+P('M12 17 C10.5 20 11.5 23 14 24.5','n')+L('M11.5 19 C11.5 22 13 24 15 24.5',2,'w')
floco=''.join(gira(60*i,L('M16 16 V4 M12.5 6.5 L16 10 L19.5 6.5',2.2,'l')) for i in range(6))+C(16,16,3,'w')
raio=P('M19 2 L7 18 H14 L11 30 L25 12 H17Z')+P('M19 2 L10 15.5 H15 L17 12Z','l')
estrela=P('M16 2 L19.5 12 L30 12.5 L21.7 19 L24.7 29 L16 23 L7.3 29 L10.3 19 L2 12.5 L12.5 12Z')+P('M16 2 L19.5 12 L16 23 L10.3 19 L2 12.5 L12.5 12Z','l')
lua=P('M21 4 A13 13 0 1 0 28 21 A10.5 10.5 0 0 1 21 4Z')+P('M21 4 A13 13 0 0 0 7 22 A12 12 0 0 1 18 8Z','l')
caveira=P('M16 4 C8 4 5 9 5 15 C5 19 8 20 9 22 V26 H23 V22 C24 20 27 19 27 15 C27 9 24 4 16 4Z','l')+C(11.5,15,3,'k')+C(20.5,15,3,'k')+P('M16 18 L18 22 H14Z','k')+L('M13 23 V26 M16 23 V26 M19 23 V26',1.2,'k')
escudo=P('M16 3 L27 7 V15 C27 22 22 27 16 30 C10 27 5 22 5 15 V7Z')+P('M16 3 L5 7 V15 C5 22 10 27 16 30Z','l')+L('M16 8 V25 M10 14 H22',2,'d')
coracao=P('M16 28 C4 19 3 13 5 9 C8 4 14 5 16 10 C18 5 24 4 27 9 C29 13 28 19 16 28Z')+L('M9 10 C7.5 12 8 14 9 16',2.2,'w')
montanha=P('M2 27 L12 8 L17 16 L21 11 L30 27Z')+P('M12 8 L17 16 L13 15 L10 18 L7.5 16.5Z','l')+P('M21 11 L25 18 L21 17 L18.7 14Z','l')
tornado=L('M5 6 H27',3.2,'l')+L('M8 11.5 H25',3,'c')+L('M10 17 H22',2.8,'l')+L('M13 22 H20',2.6,'c')+L('M15 27 H18',2.4,'l')
frasco=P('M13 4 H19 V12 L26 24 A3.5 3.5 0 0 1 23 29 H9 A3.5 3.5 0 0 1 6 24 L13 12Z','l')+P('M10 18 H22 L25 24 A3 3 0 0 1 22.5 28 H9.5 A3 3 0 0 1 7 24Z')+C(13,23,1.6,'w')+C(18,25,1.3,'w')+C(18,20.5,1.1,'w')
sol=C(16,16,6.5,'l')+C(16,16,4,'w')+''.join(gira(45*i,P('M14.2 7 L16 1.5 L17.8 7Z')) for i in range(8))
buraco=C(16,16,12,'d')+L('M28 16 A12 12 0 0 1 16 28 A10 10 0 0 1 6 18 A8.5 8.5 0 0 1 14 9 A7 7 0 0 1 22 15 A5.5 5.5 0 0 1 17 21',2.4,'l')+C(16,16,3.6,'k')+A(16,16,12.4,1.6)
coroa=P('M4 10 L10 16 L16 5 L22 16 L28 10 L25 25 H7Z')+P('M4 10 L10 16 L16 5 V25 H7Z','l')+P('M7 26 H25 V29 H7Z','d')+C(16,20,2.2,'w')
olho=P('M2 16 C8 7 24 7 30 16 C24 25 8 25 2 16Z','l')+C(16,16,5.5)+P('M16 11 L17.8 16 L16 21 L14.2 16Z','k')
rastro=L('M3 10 H12 M1.5 16 H9 M3 22 H12',2.2,'l')
lagarto=P('M6 13 L3 4 L11 9 C14 8 18 8 21 9 L29 4 L26 13 C27 17 24 19 22 21 L19 28 H13 L10 21 C8 19 5 17 6 13Z')+P('M6 13 L3 4 L11 9 L13 14 L10 21 C8 19 5 17 6 13Z','l')+P('M9 15 L13.5 17 L10 18.5Z M23 15 L18.5 17 L22 18.5Z','w')+C(14.5,25,.9,'k')+C(17.5,25,.9,'k')
caos=''.join(gira(45*i,L('M16 16 V5',2,'c' if i%2 else 'l')+P('M13 6.5 L16 1.5 L19 6.5Z','c' if i%2 else 'l')) for i in range(8))+C(16,16,3.5,'w')
calice=P('M6 5 H26 C26 14 22 18 18 19 V24 H22 V28 H10 V24 H14 V19 C10 18 6 14 6 5Z')+P('M6 5 H16 V28 H10 V24 H14 V19 C10 18 6 14 6 5Z','l')+P('M8.5 7 H23.5 C23 10 22 11 21 12 H11 C10 11 9 10 8.5 7Z','r')
lamina=P('M16 3 L19 9 L17.6 26 L16 29 L14.4 26 L13 9Z','l')+P('M16 3 L19 9 L17.6 26 L16 29Z')
orbe=C(16,16,9)+C(14,14,6,'l')+C(12.5,12.5,2.6,'w')
nuvem=P('M8 19 A5.5 5.5 0 0 1 8 8.5 A8 8 0 0 1 22 7 A6 6 0 0 1 24.5 19Z','l')+P('M8 19 A5.5 5.5 0 0 1 4 15 C12 17 22 17 28 14 A6 6 0 0 1 24.5 19Z')
meteoro=P('M28 3 L21 20 L12 11Z','l')+P('M24 3 L18 22 L8 13Z')+C(12,20,8,'d')+C(11,19,5.5)+C(9.5,18,1.7,'l')+C(14,22,1.4,'l')
punho=P('M7 13 C7 9 11 9 11.5 11 C12 8 16 8 16.5 10.5 C17 8 21 8.5 21.3 11 C22 9.5 25.5 10 25.5 13 V20 C25.5 25 22 27 18 27 H13 C9 27 7 24 7 20Z','l')+P('M7 16 H17 C19 16 19 20 17 20 H12 V23 H25 C24 26 21 27 18 27 H13 C9 27 7 24 7 20Z')+L('M11.5 11 V15 M16.5 10.5 V15 M21.3 11 V16',1.2,'d')
martelo=gira(45,P('M7 4 H25 V13 H7Z')+P('M7 4 H25 V8 H7Z','l')+P('M14.4 13 H17.6 V30 H14.4Z','d'))
soldado=C(16,9,5,'l')+P('M7 28 C7 19 11 15 16 15 C21 15 25 19 25 28Z')+P('M13 9 H19 V10.5 H13Z','k')+P('M11 5 L16 1.5 L21 5Z')
asa=P('M3 8 C12 5 18 9 29 25 C22 22 20 26 16 21 C14 24 11 21 10 17 C7 18 4 13 3 8Z')+L('M4 8.5 C12 9 18 14 27 23 M8 11 L10.5 16.5 M13 13.5 L16 20.5',1.3,'l')
pata=C(16,21,6)+C(8,14,3)+C(13,8.5,3)+C(19,8.5,3)+C(24,14,3)+C(16,21,3,'l')
garras=L('M7 4 C11 12 10 20 5 28',3,'l')+L('M16 3 C20 12 19 20 14 29',3)+L('M25 4 C29 12 28 20 23 28',3,'l')
lobo=P('M5 3 L11 9 H21 L27 3 L26 15 L20 25 L16 29 L12 25 L6 15Z')+P('M5 3 L11 9 H16 V29 L12 25 L6 15Z','l')+P('M9 14 L13.5 16 L10.5 17.5Z M23 14 L18.5 16 L21.5 17.5Z','w')+P('M14 24 H18 L16 27Z','k')
ampulheta=P('M8 3 H24 V6 H8Z M8 26 H24 V29 H8Z','d')+P('M10 6 H22 C22 12 17.5 13 17.5 16 C17.5 19 22 20 22 26 H10 C10 20 14.5 19 14.5 16 C14.5 13 10 12 10 6Z','l')+P('M12 9 H20 C19 12 16.5 13 16 15 C15.5 13 13 12 12 9Z M11.5 25.5 C12 22 15 21 16 20 C17 21 20 22 20.5 25.5Z')
cortes=''.join(L(d,2,s) for d,s in(('M3 9 L20 3','l'),('M11 15 L29 7','c'),('M3 22 L18 13','l'),('M12 25 L29 17','c'),('M8 30 L22 24','l')))
folha=L('M16 30 V14 M16 22 L9 16 M16 19 L23 12 M16 26 L22 22',2.6)+P('M9 16 C3 15 3 9 5 7 C10 8 11 12 9 16Z M23 12 C22 6 25 3 29 3 C30 8 28 11 23 12Z M16 14 C12 10 13 5 16 2 C19 5 20 10 16 14Z','l')
anel=A(16,16,12.5,2)
ondas=A(16,16,6,2,'l')+A(16,16,10.5,2)+A(16,16,14.6,1.4,'d')
cruz=P('M13 4 H19 V12 H27 V18 H19 V29 H13 V18 H5 V12 H13Z','l')+P('M16 4 H19 V12 H27 V18 H19 V29 H16Z')
giro=L('M27 13 A11.5 11.5 0 1 0 27 20',2.2,'l')+P('M23 13.5 L30 14.5 L28 7Z','l')
chao=L('M3 27 H29',2.4,'d')+L('M16 27 L13 23 L15 20 M9 27 L6 24 M23 27 L26 23',1.8,'l')
S={
'espada':espada,'chama':chama,'gota':gota,'floco':floco,'raio':raio,'estrela':estrela,'lua':lua,'caveira':caveira,'escudo':escudo,'coracao':coracao,'montanha':montanha,'tornado':tornado,'frasco':frasco,'sol':sol,'buraco':buraco,'coroa':coroa,'olho':olho,'dragao':lagarto,'caos':caos,'calice':calice,'orbe':orbe+anel,'punho':punho,'asa':asa,'pata':pata,'garras':garras,'lobo':lobo,'ampulheta':ampulheta,'cortes':cortes,'raizes':folha,'meteoro':meteoro,'martelo':martelo,
'espada_giro':em(16,16,.72,gira(45,espada))+giro,
'impacto':P('M16 2 V13 H22 L16 21 L10 13 H13 V2Z','l')+P('M16 2 H19 V13 H22 L16 21Z')+chao,
'grito':P('M4 12 H10 L20 5 V27 L10 20 H4Z')+P('M4 12 H10 L20 5 V16 H4Z','l')+L('M23.5 11 C25.5 14 25.5 18 23.5 21 M27 8 C30.5 13 30.5 19 27 24',2,'w'),
'excalibur':''.join(gira(g,P('M15 1 L16 15 L17 1Z','d')) for g in range(0,360,45))+em(16,17,.95,espada),
'passo':rastro+em(20,16,.85,gira(90,adaga)),
'capuz':P('M16 3 C7 6 6 15 6 28 H26 C26 15 25 6 16 3Z')+P('M16 3 C7 6 6 15 6 28 H11 C10 18 11 10 16 7Z','l')+P('M16 9 C11 12 11 19 13 24 H19 C21 19 21 12 16 9Z','k')+C(14,16,1.2,'w')+C(18,16,1.2,'w'),
'adagas':gira(45,adaga)+gira(-45,adaga),
'estrelas':em(9,11,.42,estrela)+em(22,9,.35,estrela)+em(18,23,.5,estrela)+L('M13 4 L10.5 7 M26 2 L23.5 5 M23 14 L20 18',1.5,'l'),
'supernova':''.join(gira(30*i,P('M14.6 12 L16 1 L17.4 12Z','l' if i%2 else 'c')) for i in range(12))+C(16,16,7,'l')+C(16,16,4,'w'),
'carga':rastro+em(20,16,.8,escudo),
'cupula':P('M4 24 A12 13 0 0 1 28 24Z','d')+L('M4 24 A12 13 0 0 1 28 24Z',2.2,'l')+L('M10 23 A6 10 0 0 1 16 11 A6 10 0 0 1 22 23 M16 11 V23',1.4)+L('M2 27 H30',2.2,'c'),
'torre':P('M6 4 H11 V8 H13.5 V4 H18.5 V8 H21 V4 H26 V12 L24 14 V28 H8 V14 L6 12Z')+P('M6 4 H11 V8 H13.5 V4 H16 V28 H8 V14 L6 12Z','l')+P('M13 28 V22 A3 3 0 0 1 19 22 V28Z','k'),
'escudo_sol':''.join(gira(g,P('M14.5 4 L16 0 L17.5 4Z','w')) for g in range(0,360,30))+em(16,16,.75,escudo),
'corte_gota':P('M4 24 C14 24 24 16 28 4 C29 18 20 28 8 29Z')+P('M4 24 C14 24 24 16 28 4 C24 18 16 25 4 24Z','l')+em(8,9,.4,gota),
'dreno':em(9,16,.55,gota)+L('M16 16 H27',2.8,'l')+P('M23 10.5 L30 16 L23 21.5Z','l')+L('M17 9 C20 6 24 6 26 7 M17 23 C20 26 24 26 26 25',1.6),
'laminas3':em(7,18,.75,lamina)+em(16,14,.9,lamina)+em(25,18,.75,lamina),
'circulo_laminas':''.join(gira(60*i,em(16,7,.42,lamina)) for i in range(6))+C(16,16,3,'w')+A(16,16,9,1.2,'d'),
'exercito':em(6,20,.55,espada)+em(26,20,.55,espada)+em(11,16,.65,espada)+em(21,16,.65,espada)+em(16,14,.8,espada),
'leque':''.join(G(f'rotate({g} 16 27)',em(16,14,.75,lamina)) for g in(-64,64,-32,32,0))+C(16,27,2.6,'w'),
'soldado':soldado,'lanca':gira(45,P('M16 0 L20 8 L16 12 L12 8Z','l')+P('M15 11 H17 V32 H15Z','d')+L('M11 14 H21',2)),
'noite':em(16,16,1,C(16,16,14,'d'))+em(16,16,.8,olho)+em(6,6,.25,estrela)+em(26,26,.25,estrela),
'legiao':em(7,20,.6,soldado)+em(25,20,.6,soldado)+em(16,17,.8,soldado)+em(16,4,.35,coroa),
'estacas':P('M2 28 L7 9 L12 28Z','l')+P('M10 28 L16 2 L22 28Z')+P('M10 28 L16 2 V28Z','l')+P('M20 28 L25 11 L30 28Z'),
'prisao':P('M8 5 L24 5 L29 16 L24 28 H8 L3 16Z','d')+L('M8 5 L24 5 L29 16 L24 28 H8 L3 16Z M11 5 V28 M16 5 V28 M21 5 V28',2,'l')+C(16,17,3.5),
'nevasca':nuvem+em(9,25,.32,floco)+em(17,27,.3,floco)+em(24,24,.32,floco),
'era':A(16,16,14,1.8)+em(16,16,.9,floco)+''.join(gira(60*i+30,P('M14.8 6 L16 1 L17.2 6Z','w')) for i in range(6)),
'sopro':P('M3 16 C10 10 18 4 29 5 C24 9 27 12 30 14 C25 15 27 20 30 22 C24 22 26 26 28 28 C18 28 10 22 3 16Z')+P('M4 16 C12 12 17 9 23 10 C20 13 22 15 24 16 C20 17 21 20 23 22 C16 22 11 20 4 16Z','l')+C(5,16,2.6,'w'),
'vulcao':P('M2 29 L11 14 H21 L30 29Z','d')+P('M11 14 H21 L23 18 L19 17 L18 22 L15 17 L12 21 L9 17.5Z')+P('M16 1 C18 6 22 8 20 13 H12 C10 9 14 8 16 1Z','l')+C(8,7,1.6,'l')+C(24,6,1.6,'l'),
'meteoros':em(8,10,.5,meteoro)+em(23,9,.42,meteoro)+em(18,23,.6,meteoro),
'trovao':rastro+em(21,16,.85,raio),
'campo':A(16,16,13,1.6)+''.join(gira(90*i,em(16,7,.42,raio)) for i in range(4))+C(16,16,2.6,'w'),
'ira':nuvem+em(9,25,.42,raio)+em(17,26,.45,raio)+em(25,24,.42,raio),
'toxica':nuvem+C(9,24,2.4)+C(16,27,2,'l')+C(23,24,2.4)+C(12,12.5,1.8,'k')+C(19,12.5,1.8,'k'),
'mao':P('M9 29 L6 17 C5 14 8 13 9.5 16 L10 6 C10 3.5 13 3.5 13.2 6 L13.6 13 L14.2 4 C14.4 1.8 17.4 1.8 17.6 4 L17.8 13 L19 5.5 C19.5 3.3 22.3 3.8 22 6 L21.5 15 L23.5 10 C24.5 8 27 9 26.3 11.5 L23 22 L22 29Z','l')+P('M9 29 L7.5 22 C13 25 18 25 23 21 L22 29Z')+C(15.5,20,2.6,'k'),
'praga':C(16,16,7)+C(14,14,3,'l')+''.join(gira(45*i,L('M16 9 V4',1.8)+C(16,3.5,1.9,'l')) for i in range(8))+C(18.5,18,1.6,'k')+C(13,18.5,1.2,'k'),
'pandemia':em(16,16,.8,caveira)+''.join(gira(60*i,C(16,2.5,1.8)) for i in range(6))+A(16,16,13.4,1),
'lua_cheia':C(16,16,12,'l')+C(16,16,12,'n')+P('M16 4 A12 12 0 0 1 16 28 A15 15 0 0 0 16 4Z')+C(11,12,2.4)+C(13,21,1.8)+C(17.5,15.5,1.3),
'terremoto':ondas+em(16,16,.5,martelo),
'kunai':gira(45,P('M16 1 L20 9 L17.5 19 H14.5 L12 9Z','l')+P('M16 1 L20 9 L17.5 19 H16Z')+P('M14.8 19 H17.2 V25 H14.8Z','d')+A(16,27.5,2.6,1.6,'l')),
'execucao':A(16,16,11.5,2)+L('M16 1 V8 M16 24 V31 M1 16 H8 M24 16 H31',2)+em(16,16,.62,adaga),
'maca':gira(45,C(16,9,6.5)+C(14.3,7.5,2.6,'l')+''.join(G(f'rotate({g} 16 9)',P('M14.4 3 L16 -.5 L17.6 3Z','l')) for g in range(0,360,45))+P('M14.6 15 H17.4 V30 H14.6Z','d')),
'juramento':A(16,6,5,1.6,'w')+em(16,18,.85,cruz),
'foice':P('M5 9 C12 1 24 1 29 12 C23 7 16 7 12 11Z','l')+P('M9 7 C15 3 24 3 29 12 C23 7 16 7 12 11Z')+gira(0,L('M11 8 L22 30',2.6,'d')),
'colheita':L('M28 16 A12 12 0 0 1 8 25 M4 16 A12 12 0 0 1 24 7',2.4,'l')+P('M4 25 L11 20 L11.5 28Z M28 7 L21 12 L20.5 4Z','l')+em(16,16,.5,gota),
'cacadoras':C(16,16,4,'w')+''.join(gira(120*i,em(16,7,.6,lamina)) for i in range(3))+A(16,16,6.5,1.4),
'guarda':em(16,16,.55,escudo)+''.join(gira(60*i+30,em(16,4.5,.33,lamina)) for i in range(6)),
'misseis':L('M3 24 C8 24 11 20 14 14 M5 30 C12 30 16 25 20 19 M2 17 C5 17 7 13 9 9',1.8,'d')+em(11,7,.36,estrela)+em(17,12,.42,estrela)+em(23,17,.48,estrela),
'cura':coracao+em(16,16,.42,P('M13 4 H19 V13 H28 V19 H19 V28 H13 V19 H4 V13 H13Z','w')),
'escudo_arcano':A(16,16,14,1.4,'l')+em(16,16,.78,escudo)+em(16,15,.3,estrela),
'portal':f'<ellipse cx="16" cy="16" rx="9" ry="13" fill="{{d}}" stroke="{{l}}" stroke-width="2.2"/>'+'<ellipse cx="16" cy="16" rx="5" ry="8.5" fill="{c}"/>'+L('M12 16 H22',2.2,'w')+P('M19 12 L24 16 L19 20Z','w'),
'corrente':C(6,7,3,'l')+C(25,11,3,'l')+C(8,22,3,'l')+C(25,27,3,'l')+L('M6 7 L14 11 L17 7 L25 11 L17 14 L18 18 L8 22 L16 23 L17 27 L25 27',1.8,'w'),
'santuario':P('M3 12 L16 3 L29 12Z')+P('M3 12 L16 3 V12Z','l')+P('M6 13 H9 V25 H6Z M12 13 H15 V25 H12Z M17 13 H20 V25 H17Z M23 13 H26 V25 H23Z','l')+P('M3 26 H29 V29 H3Z'),
'onda':P('M2 27 C2 13 9 5 18 5 C26 5 29 11 27 16 C25 12 20 11 18 14 C16 18 20 22 30 22 V28 H2Z')+P('M2 27 C2 13 9 5 18 5 C22 5 25 6.5 26.5 9 C20 7 14 10 13 16 C12 21 14 25 18 28 H2Z','l')+C(28,6,1.4,'w')+C(24,2.5,1.2,'w'),
'feixe':P('M1 13 H31 V19 H1Z','c')+P('M1 14.7 H31 V17.3 H1Z','w')+em(8,16,.6,sol),
'presa':P('M7 5 C16 4 25 8 26 28 C20 22 9 18 7 5Z','l')+P('M12 5 C19 6 25 12 26 28 C22 20 14 15 12 5Z'),
'partido':coracao+L('M17 8 L13 14 L18 17 L14 22 L16 27',2,'k'),
'mente':P('M16 4 C8 4 5 9 6 14 C4 17 6 20 8 20 V26 H18 V22 C24 22 27 17 26 12 C25 7 21 4 16 4Z')+em(16,13,.45,estrela),
'costas':em(20,16,.75,soldado)+em(8,17,.62,gira(90,adaga)),
'alvo':A(16,16,12,2)+A(16,16,6.5,2,'l')+C(16,16,2.6,'w'),
'trindade':A(16,10,7,2.2)+A(10,20,7,2.2,'l')+A(22,20,7,2.2,'w'),
'espinhos':em(16,16,.68,escudo)+''.join(gira(45*i,P('M14 5 L16 -.5 L18 5Z','l')) for i in range(8)),
'esquiva':em(20,16,.8,soldado)+G('translate(-8 0)',L('M14 5 C10 8 10 22 13 27 M8.5 8 C6 12 6 20 8 24',2,'l')),
'recarga':giro+em(16,16,.5,raio),
'esporos':C(16,16,5,'l')+''.join(gira(60*i,C(16,5,2.6)+L('M16 11 V8',1.4)) for i in range(6))+C(16,16,2,'w'),
}
COR=dict(terra='#a87c4f',agua='#38a4f5',vento='#8fe0cf',veneno='#74cf2c',gelo='#7fd4ff',fogo='#ff7a1f',raio='#ffd92e',sangue='#ef3a48',luz='#ffdf7a',sombra='#9a56e0',astral='#c06cf0',vazio='#1fb8ae',wither='#7d8c99',dragao='#d04fd8',caos='#e04dff',supremo='#f2b632',trindade='#ff5468')
def mis(a,b,t):
    a,b=(tuple(int(x[i:i+2],16) for i in(1,3,5)) for x in(a,b));return '#%02x%02x%02x'%tuple(round(p+(q-p)*t) for p,q in zip(a,b))
def tinta(s,c):
    return s.replace('{c}',c).replace('{l}',mis(c,'#ffffff',.5)).replace('{d}',mis(c,'#000000',.45)).replace('{w}','#ffffff').replace('{k}',mis(c,'#08060c',.85)).replace('{r}','#c81e3a').replace('{n}','none')
def svg(corpo,n,vb='0 0 32 32'):
    r=subprocess.run(['rsvg-convert','-w',str(n),'-h',str(n)],input=f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}">{corpo}</svg>'.encode(),capture_output=True)
    if r.returncode:raise SystemExit(r.stderr.decode()+corpo)
    return Image.open(io.BytesIO(r.stdout)).convert('RGBA')
FUNDO=dict(
 ativa='<rect x="1" y="1" width="30" height="30" rx="6" fill="{q}"/><rect x="2.2" y="2.2" width="27.6" height="27.6" rx="5" fill="url(#g)" stroke="{l}" stroke-width="1.6"/>',
 suprema='<rect x="0.6" y="0.6" width="30.8" height="30.8" rx="6" fill="#4a2c05"/><rect x="2" y="2" width="28" height="28" rx="5" fill="url(#g)" stroke="#ffcf4a" stroke-width="2.4"/><path d="M2 8 V2 H8 M24 2 H30 V8 M30 24 V30 H24 M8 30 H2 V24" fill="none" stroke="#fff2b8" stroke-width="2.4"/>',
 passiva='<circle cx="16" cy="16" r="15.4" fill="{q}"/><circle cx="16" cy="16" r="14" fill="url(#g)" stroke="{c}" stroke-width="1.6"/>')
def icone(nome,simb,el,tipo):
    c=COR[el];g=f'<defs><radialGradient id="g" cx=".5" cy=".35" r=".8"><stop offset="0" stop-color="{mis(c,"#14101c",.55)}"/><stop offset="1" stop-color="{mis(c,"#0a0810",.88)}"/></radialGradient></defs>'
    e=.72 if tipo=='passiva' else .78
    fora=tinta(S[simb],c)
    # contorno escuro para o desenho saltar do fundo
    borda=''.join(f'<g transform="translate({x} {y})">{tinta(S[simb],mis(c,"#050308",.92)).replace("#ffffff",mis(c,"#050308",.92))}</g>' for x,y in((-1.1,0),(1.1,0),(0,-1.1),(0,1.4)))
    im=svg(g+tinta(FUNDO[tipo].replace('{q}',mis(c,'#000000',.75)),c)+f'<g transform="translate(16 16) scale({e}) translate(-16 -16)">{borda}{fora}</g>',256).resize((32,32),Image.BOX)
    a=im.getchannel('A').point(lambda v:255 if v>110 else 0);q=im.convert('RGB').quantize(28).convert('RGBA');q.putalpha(a)
    os.makedirs(SAI+'simbolo',exist_ok=True);q.save(SAI+f'simbolo/{nome}.png')
def solto(el,simb):
    """Símbolo do elemento sem fundo, para a barra e os selos."""
    im=svg(f'<g transform="translate(16 16) scale(.96) translate(-16 -16)">{tinta(S[simb],COR[el])}</g>',256);im.resize((32,32),Image.BOX).save(SAI+f'simbolo/el_{el}.png')
def selo(el,simb):
    """Círculo mágico em tons de branco: a cor entra no jogo."""
    n=dict(fogo=6,agua=5,terra=4,vento=3,gelo=6,raio=8,luz=8,sombra=5,sangue=3,astral=7,vazio=9,veneno=5,wither=4,dragao=5,caos=8,supremo=12,trindade=3)[el]
    b='<g fill="none" stroke="#fff" stroke-linejoin="round">'
    b+='<circle cx="64" cy="64" r="61" stroke-width="2.4"/><circle cx="64" cy="64" r="56" stroke-width="1"/><circle cx="64" cy="64" r="45" stroke-width="1.6"/><circle cx="64" cy="64" r="24" stroke-width="2"/>'
    pt=lambda k,r,t:(64+math.sin(2*math.pi*k/t)*r,64-math.cos(2*math.pi*k/t)*r)
    pula=1 if n in(3,4,6) else 2 if n<8 else 3
    for ini in range(math.gcd(n,pula)):
        q=[pt(ini+i*pula,45,n) for i in range(n//math.gcd(n,pula))];b+='<path d="M'+' L'.join(f'{x:.1f} {y:.1f}' for x,y in q)+'Z" stroke-width="1.8"/>'
    if n==3:b+='<path d="M64 41 A23 23 0 0 1 84 75 M44 75 A23 23 0 0 1 64 41" stroke-width="1.8"/><circle cx="64" cy="64" r="33" stroke-width="1.2"/>'
    if n in(4,6):q=[pt(i+.5,45,n) for i in range(n)];b+='<path d="M'+' L'.join(f'{x:.1f} {y:.1f}' for x,y in q)+'Z" stroke-width="1.8"/>'
    for i in range(n):x,y=pt(i,45,n);b+=f'<circle cx="{x:.1f}" cy="{y:.1f}" r="4.2" fill="#fff" stroke="none"/>'
    # runas inventadas em volta, diferentes em cada elemento
    import random;R=random.Random(el)
    for i in range(20):
        p=[(R.choice((-2.2,0,2.2)),R.choice((-3.4,0,3.4))) for _ in range(4)]
        b+=f'<g transform="rotate({i*18} 64 64) translate(64 13.6)"><path d="M'+' L'.join(f'{x} {y}' for x,y in p)+'" stroke-width="1.5"/></g>'
    b+='</g>'
    b+=f'<g transform="translate(64 64) scale(1.05) translate(-16 -16)">{tinta(S[simb],"#d0d0d0")}</g>'
    os.makedirs(SAI+'selo',exist_ok=True);svg(b,128,'0 0 128 128').save(SAI+f'selo/{el}.png')
ELS=dict(terra='montanha',agua='gota',vento='tornado',veneno='frasco',gelo='floco',fogo='chama',raio='raio',sangue='corte_gota',luz='sol',sombra='lua',astral='estrela',vazio='buraco',wither='caveira',dragao='dragao',caos='caos',supremo='coroa',trindade='trindade')
CEL=dict(guerreiro='fogo',assassino='sombra',arcano='astral',guardiao='luz',sanguinario='sangue',invocador='vazio',crepusculo='sombra',inverno='gelo',cinzas='fogo',tempestade='raio',podridao='veneno',lua='astral')
HC=dict(guerreiro='espada_giro impacto grito excalibur',assassino='passo capuz adagas cortes',arcano='orbe floco estrelas supernova',guardiao='carga cupula torre escudo_sol',sanguinario='corte_gota dreno lua calice',invocador='laminas3 circulo_laminas exercito leque',crepusculo='soldado lanca noite legiao',inverno='estacas prisao nevasca era',cinzas='sopro meteoro vulcao meteoros',tempestade='raio trovao campo ira',podridao='toxica mao praga pandemia',lua='pata lobo garras lua_cheia')
PA=dict(guerreiro='punho partido espada',assassino='costas esquiva alvo',arcano='mente escudo_arcano recarga',guardiao='escudo espinhos torre',sanguinario='gota partido coracao',invocador='guarda recarga laminas3',crepusculo='soldado lua legiao',inverno='mao coracao estacas',cinzas='punho escudo chama',tempestade='corrente raio recarga',podridao='adaga_podre frasco esporos',lua='lobo garras coracao')
S['adaga_podre']=adaga+C(8,10,2)+C(24,14,1.7,'l')+C(9,22,1.4,'l')
AR=dict(martelo_guerra='martelo terremoto fogo',kunai_sombria='kunai execucao sombra',maca_sagrada='maca juramento luz',ceifa_rubra='foice colheita sangue',orbe_laminas='cacadoras guarda vazio')
MA='misseis:astral cura:luz escudo_arcano:astral portal:astral corrente:raio raizes:veneno santuario:luz meteoro:fogo ampulheta:vazio'.split()
CA=dict(terra='montanha',agua='onda',vento='tornado',veneno='toxica',gelo='nevasca',fogo='meteoro',raio='ira',sangue='dreno',luz='feixe',sombra='noite',astral='estrelas',vazio='buraco',wither='pandemia',dragao='sopro',caos='caos')
PE=dict(lobo=('gelo','presa lobo pata'),fenix=('fogo','chama cura meteoros'),golem=('astral','punho terremoto cupula'),dragao=('dragao','garras sopro impacto asa'))
if __name__=='__main__':
    L_=[]
    for g,l in HC.items():
        for i,s in enumerate(l.split()):L_.append((f'hc_{g}_{i}',s,CEL[g],'suprema' if i==3 else 'ativa'))
    for g,l in PA.items():
        for i,s in enumerate(l.split()):L_.append((f'pa_{g}_{i}',s,CEL[g],'passiva'))
    for g,l in AR.items():
        a,b,e=l.split();L_+=[(f'hc_{g}_0',a,e,'ativa'),(f'hc_{g}_1',b,e,'ativa')]
    for i,x in enumerate(MA):s,e=x.split(':');L_.append((f'hc_magia_{i}',s,e,'ativa'))
    for e,s in CA.items():L_.append((f'cajado_{e}',s,e,'ativa'))
    for g,(e,l) in PE.items():
        for i,s in enumerate(l.split()):L_.append((f'pet_{g}_{i}',s,e,'passiva' if i==0 else 'ativa'))
    for x in L_:icone(*x)
    for e,s in ELS.items():solto(e,s);selo(e,s)
    ns=[x[0] for x in L_]+[f'el_{e}' for e in ELS];K=16;im=Image.new('RGBA',(K*72,(len(ns)+K-1)//K*72),(40,38,50,255))
    for i,n in enumerate(ns):
        t=Image.open(SAI+f'simbolo/{n}.png').resize((64,64),0);im.paste(t,(i%K*72+4,i//K*72+4),t)
    im.save('/tmp/simbolos.png');print(len(ns),'símbolos',len(ELS),'selos')
    im=Image.new('RGBA',(6*200,3*200),(20,18,28,255))
    for i,e in enumerate(ELS):
        t=Image.open(SAI+f'selo/{e}.png').resize((190,190));im.paste(t,(i%6*200+5,i//6*200+5),t)
    im.save('/tmp/selos.png')
