"""9.2: os sons próprios de armas, luvas, poderes, monstros e chefes, feitos só com contas (senos, ruído e filtros), com as ferramentas de sons.py.
Rode uma vez: grava em arte/sons. nome-1, nome-2... são variações do mesmo som, sorteadas pelo jogo. No fim está a lista do que cada um substitui."""
import os,sys
_A=os.path.dirname(os.path.abspath(__file__));_n=__name__;exec(compile(open(_A+'/sons.py').read().split("if __name__=='__main__':")[0],'sons.py','exec'))
TROCA='''entity.player.attack.sweep=corte_ar entity.player.attack.strong=bate_lamina entity.player.attack.weak=bate_fraco entity.player.attack.crit=bate_critico entity.player.attack.knockback=bate_soco entity.player.attack.nodamage=corte_ar
entity.generic.explode=explosao entity.firework_rocket.large_blast=explosao_pequena entity.firework_rocket.blast=explosao_pequena entity.warden.sonic_boom=estrondo entity.warden.sonic_charge=carga entity.enderman.teleport=sumico entity.shulker.teleport=sumico
entity.ender_dragon.growl=rugido entity.ravager.roar=rugido_fera entity.warden.roar=rugido_fundo entity.wither.spawn=rugido_fundo entity.wither.ambient=rugido_fundo entity.warden.emerge=rugido_fundo entity.elder_guardian.ambient=rugido_fundo entity.wolf.growl=rosna entity.wolf.howl=uivo
block.glass.break=estilhaca block.amethyst_block.break=estilhaca block.anvil.land=bigorna block.anvil.use=forja entity.iron_golem.repair=forja entity.iron_golem.attack=bate_pesado block.smithing_table.use=forja block.grindstone.use=amola
item.mace.smash_ground=esmaga item.mace.smash_ground_heavy=esmaga_forte item.mace.smash_air=bate_pesado entity.warden.attack_impact=bate_pesado item.trident.throw=lanca_vai item.trident.hit_ground=crava item.trident.hit=crava item.trident.return=lanca_volta item.trident.thunder=trovao item.trident.riptide_2=arranque
entity.lightning_bolt.impact=raio_cai entity.lightning_bolt.thunder=trovao entity.evoker.prepare_summon=conjura entity.evoker.cast_spell=conjura entity.evoker.prepare_attack=prepara entity.evoker_fangs.attack=espinhos entity.evoker.prepare_wololo=conjura
block.beacon.activate=acende block.beacon.power_select=acende block.beacon.deactivate=apaga block.conduit.activate=acende block.respawn_anchor.charge=carga block.respawn_anchor.deplete=apaga block.end_portal.spawn=portal block.end_portal_frame.fill=encaixa block.portal.travel=portal block.portal.trigger=portal
item.totem.use=renasce item.shield.block=bloqueia item.shield.break=quebra_guarda entity.item.break=quebra_guarda entity.wither.shoot=disparo entity.blaze.shoot=sopro_fogo entity.ghast.shoot=sopro_fogo item.firecharge.use=sopro_fogo entity.shulker.shoot=disparo entity.breeze.shoot=sopro_vento entity.breeze.jump=salto entity.breeze.wind_burst=sopro_vento entity.goat.long_jump=salto
entity.guardian.attack=feixe entity.ender_dragon.flap=asas entity.phantom.flap=asas entity.bat.takeoff=asas entity.parrot.fly=asas entity.phantom.swoop=asas entity.phantom.bite=morde entity.arrow.shoot=flecha_sai item.crossbow.shoot=flecha_sai entity.arrow.hit=flecha_bate
block.bell.use=sino block.bell.resonate=sino_longe block.note_block.bell=toque block.amethyst_block.chime=toque block.amethyst_block.hit=toque block.amethyst_block.resonate=sino_longe entity.firework_rocket.twinkle=toque
block.stone.break=pedra block.deepslate.break=pedra block.stone.place=pedra entity.generic.splash=respinga entity.player.splash.high_speed=respinga entity.warden.heartbeat=coracao block.chain.place=corrente block.sand.break=areia block.roots.break=raizes
entity.slime.squish=gosma block.slime_block.break=gosma block.slime_block.fall=gosma entity.fishing_bobber.retrieve=puxa entity.player.hurt_freeze=congela block.fire.extinguish=apaga_fogo particle.soul_escape=alma entity.vex.hurt=alma entity.vex.ambient=alma entity.warden.dig=areia entity.firework_rocket.launch=lanca_vai
entity.experience_orb.pickup=moeda entity.player.levelup=nivel ui.toast.challenge_complete=vitoria event.raid.horn=berrante item.armor.equip_chain=veste_metal item.armor.equip_netherite=veste_metal item.armor.equip_turtle=veste_metal item.armor.equip_leather=veste_couro block.vault.close_shutter=corrente entity.wither.break_block=esmaga_forte entity.wither.hurt=rugido_fundo entity.ender_eye.launch=lanca_volta'''
_b=lambda n,s=.9:R.uniform(n*s,n/s)
def _z(s):return np.zeros(int(T*s))
def ar(s,f0,f1,f2,q=.35,g=1.,p=.45):
    """o ar cortado: ruído que sobe e desce de tom"""
    return varre(ruido(s),curva(s,(0,f0),(p,f1),(1,f2)),q)*curva(s,(0,0),(p*.8,1),(p*1.2,.8),(1,0))*g*3
def fio(f,s=.5,g=.3,cai=9):return sino(f,s,((1,1),(2.31,.7),(3.67,.5),(5.13,.35),(7.4,.2)),cai)*g
def baque(f=70,s=.28,g=1.5,cai=7):return seno(curva(s,(0,f*2.6),(.12,f*1.2),(1,f*.7)))*env(s,.001,cai)*g
def estalo(s=.05,a=900,b=7000,g=1.,cai=8):return passa(ruido(s),a,b)*env(s,.0006,cai)*g
def carne(g=1.):return soma((0,grave(ruido(.16),700)*env(.16,.001,8)*2.2),(.004,passa(ruido(.12),300,1800)*env(.12,.002,9)*1.1))*g
def trinca(s,n,a,b,d=.02,g=1.):return soma((s,_z(.001)),*[(s*(i/n)**1.6*R.uniform(.8,1),estalo(d,a,b,R.uniform(.3,1))) for i in range(n)])*g
# ---------- o ar das armas ----------
def corte_ar():return soma((0,ar(.26,_b(700),_b(2900),_b(900),.32)),(.03,fio(_b(3100),.28,.05,12)))
def corte_pesado():return soma((0,ar(.42,_b(240),_b(1050),_b(260),.45,1.3)),(.05,grave(ruido(.32),260)*np.hanning(int(T*.32))*2.2))
def corte_adaga():return ar(.15,_b(1500),_b(5200),_b(2200),.3,.9,.4)
def corte_lanca():return soma((0,ar(.22,_b(500),_b(2100),_b(3300),.28,1.,.6)),(.02,seno(curva(.18,(0,_b(190)),(1,120)))*np.hanning(int(T*.18))*.25))
def corte_foice():return soma((0,ar(.46,_b(420),_b(2300),_b(380),.24,1.1,.55)),(.10,fio(_b(1750),.5,.10,8)),(.0,ar(.46,_b(210),_b(700),_b(200),.4,.7,.55)))
def soco_ar():return soma((0,ar(.16,_b(320),_b(1200),_b(500),.5,1.1,.35)),(.0,grave(ruido(.12),300)*np.hanning(int(T*.12))*1.5))
def cajado_ar():return soma((0,ar(.34,_b(380),_b(1500),_b(500),.3,.7)),(.04,sino(_b(880),.6,((1,1),(2,.5),(3.01,.25)),6)*.22),(.09,sino(_b(1318),.5,((1,1),(2.02,.4)),7)*.15))
# ---------- o que cada arma faz ao acertar ----------
def bate_lamina():return soma((0,carne(.9)),(0,estalo(.03,2500,11000,1.3)),(.004,fio(_b(2300),.42,.24,11)),(.01,ar(.14,3800,2200,900,.35,.5,.1)),(0,baque(95,.14,.7,9)))
def bate_fraco():return soma((0,carne(.6)),(0,estalo(.02,1500,6000,.6)))
def bate_pesado():return sala(soma((0,baque(_b(58),.36,2.0,6)),(0,carne(1.3)),(0,estalo(.05,700,5000,1.4)),(.01,trinca(.22,7,300,2600,.03,.8)),(.004,fio(_b(640),.5,.22,9))),.35,.12,2500)
def bate_soco():return soma((0,baque(_b(105),.17,1.7,9)),(0,estalo(.022,1200,5200,1.5,9)),(.002,carne(.9)),(.03,estalo(.05,300,1200,.6)))
def bate_critico():return sala(soma((0,bate_lamina()*.9),(0,baque(70,.22,1.3)),(.02,fio(_b(3520),.7,.30,7)),(.05,fio(_b(4700),.6,.18,8))),.5,.2,9000)
def bloqueia():return sala(soma((0,estalo(.03,1800,9000,1.5)),(0,fio(_b(1180),.7,.42,7)),(.003,fio(_b(1790),.6,.30,8)),(0,baque(120,.12,.8,9))),.5,.2,8000)
def apara():return sala(soma((0,estalo(.02,3500,13000,1.7)),(0,sino(_b(2637),1.0,((1,1),(1.503,.7),(2.76,.5),(4.1,.35),(5.9,.2)),5)*.5),(.02,sino(_b(3951),.9,((1,1),(2.1,.4)),6)*.3),(.03,trinca(.18,9,5000,14000,.008,.5))),1.0,.3,11000)
def quebra_guarda():return sala(soma((0,estalo(.06,500,7000,1.8)),(0,fio(_b(520),.6,.5,7)),(.02,trinca(.4,14,900,8000,.025,1.1)),(0,baque(64,.3,1.4))),.6,.2,5000)
def crava():return soma((0,estalo(.03,900,6000,1.4)),(0,baque(130,.12,1.1,9)),(.01,seno(_b(240)*(1+.02*np.sin(2*np.pi*28*t(.5))),None)*env(.5,.002,7)*.4 if 0 else seno(np.full(int(T*.5),_b(240))*(1+.03*np.sin(2*np.pi*28*t(.5))))*env(.5,.002,7)*.4),(.0,fio(_b(1500),.4,.12,10)))
def lanca_vai():return soma((0,ar(.5,_b(500),_b(2600),_b(1300),.22,1.2,.25)),(0,seno(curva(.4,(0,520),(1,190)))*env(.4,.01,5)*.22))
def lanca_volta():return soma((0,ar(.45,_b(900),_b(1500),_b(3600),.22,.9,.7)),(.26,fio(_b(1960),.5,.18,8)))
def flecha_sai():return soma((0,seno(curva(.16,(0,_b(260)),(1,_b(150))))*env(.16,.001,8)*.8),(0,estalo(.02,1200,6000,.9)),(.01,ar(.2,1400,3600,1800,.25,.7,.3)))
def flecha_bate():return soma((0,estalo(.02,1200,7000,1.3)),(0,baque(170,.08,.9,9)),(.01,seno(np.full(int(T*.25),_b(330))*(1+.04*np.sin(2*np.pi*36*t(.25))))*env(.25,.001,8)*.3))
# ---------- pancadas e estouros ----------
def explosao():return sala(soma((0,ruido(.06)*env(.06,.0005,6)*1.6),(0,grave(ruido(1.1),420)*env(1.1,.004,4.5)*4),(0,baque(46,.7,2.4,5)),(.05,passa(ruido(.9),500,3200)*env(.9,.01,6)*.9),(.12,trinca(.7,14,300,2400,.04,.8))),1.1,.3,2200)
def explosao_pequena():return sala(soma((0,ruido(.03)*env(.03,.0005,6)*1.4),(0,grave(ruido(.5),800)*env(.5,.003,6)*2.4),(0,baque(80,.3,1.4)),(.06,trinca(.4,12,2500,9000,.01,.5))),.7,.25,4000)
def esmaga():return sala(soma((0,baque(_b(52),.45,2.2,6)),(0,grave(ruido(.3),600)*env(.3,.001,7)*2.4),(.02,trinca(.45,14,200,2200,.035,1.1))),.5,.18,1800)
def esmaga_forte():return sala(soma((0,baque(40,.8,2.8,5)),(0,ruido(.04)*env(.04,.0005,6)*1.2),(0,grave(ruido(.7),380)*env(.7,.002,5)*3.6),(.04,trinca(.9,24,160,1900,.05,1.3)),(.0,seno(curva(1.0,(0,60),(1,24)))*env(1.0,.01,3)*1.2)),1.1,.3,1600)
def pedra():return soma((0,estalo(.05,300,3200,1.3)),(.01,trinca(.2,7,220,2600,.03,1.)),(0,baque(110,.1,.8,9)))
def estilhaca():return sala(soma((0,estalo(.03,3500,14000,.7)),(.0,trinca(.45,22,3000,13000,.012,.9)),*[(R.uniform(0,.3),fio(R.uniform(2600,6800),.35,.13,11)) for _ in range(8)]),.6,.2,11000)
def estrondo():
    s=1.2;f=curva(s,(0,240),(.08,70),(1,28));return sala(soma((0,seno(f)*env(s,.004,3)*2.4),(0,varre(ruido(s),curva(s,(0,3800),(.15,900),(1,120)),.7)*env(s,.002,4.5)*2.4),(.05,serra(f*2)*env(s,.01,6)*.4)),1.4,.35,2600)
def trovao():
    s=1.9;return sala(soma((0,ruido(.05)*env(.05,.0004,5)*1.7),(0,grave(ruido(s),260)*(.6+.4*np.abs(np.sin(2*np.pi*2.3*t(s)+.6)))*env(s,.003,2.8)*4.2),(.04,passa(ruido(.5),300,2600)*env(.5,.002,6)*1.1)),1.8,.4,1600)
def raio_cai():
    s=.55;z=np.sign(seno(curva(s,(0,140),(1,70))+R.standard_normal(int(T*s))*260))*.4*env(s,.001,7);return sala(soma((0,ruido(.035)*env(.035,.0004,5)*.7),(0,passa(z,400,9000)),(0,grave(ruido(.5),180)*env(.5,.003,5)*3),(.05,trinca(.35,14,3500,13000,.008,.8))),.9,.25,6000)
def bigorna():return sala(soma((0,estalo(.02,1500,9000,1.4)),(0,sino(_b(410,.97),1.5,((1,1),(2.71,.8),(5.18,.55),(8.2,.35),(11.3,.2)),4)*.6),(0,baque(90,.15,1.2,8))),.9,.22,7000)
def forja():return sala(soma(*[(a,soma((0,estalo(.018,1800,10000,1.2)),(0,sino(f,.7,((1,1),(2.8,.6),(5.3,.35)),7)*.45))) for a,f in((0,_b(620,.98)),(.17,_b(700,.98)),(.34,_b(620,.98)))]),.6,.2,8000)
def amola():
    s=.9;return passa(ruido(s),2200,9000)*(.55+.45*np.sin(2*np.pi*11*t(s)))*np.hanning(int(T*s))*1.2+sum(seno(f*(1+.01*np.sin(2*np.pi*11*t(s))))*np.hanning(int(T*s))*.09 for f in(2650,3920,5210))
# ---------- magia ----------
def conjura():
    s=1.0;v=(110,164.8,220,329.6);return sala(sum(seno(f*(1+.004*np.sin(2*np.pi*(3+i)*t(s))))*curva(s,(0,0),(.5,1),(1,0))*.35 for i,f in enumerate(v))+varre(ruido(s),curva(s,(0,300),(.7,3000),(1,900)),.2)*curva(s,(0,0),(.65,1),(1,0))*1.6+soma((s,_z(.001)),*[(.1+i*.09,sino(f,.5,((1,1),(3,.3)),7)*.16) for i,f in enumerate((659,880,1318,1760,2093))])[:int(T*s)],1.2,.4,6000)
def prepara():return sala(soma((0,ar(.45,260,1500,2600,.25,.8,.8)),(0,seno(curva(.45,(0,140),(1,330)))*curva(.45,(0,0),(.8,1),(1,0))*.5),(.36,fio(1980,.35,.16,10))),.5,.2,6000)
def espinhos():return soma(*[(i*.045,soma((0,estalo(.04,500,4200,1.1)),(0,ar(.12,500,2400,1400,.35,.7,.3)))) for i in range(4)],(0,baque(80,.2,1.)))
def acende():return sala(soma((0,seno(curva(.9,(0,130),(1,392)))*curva(.9,(0,0),(.7,1),(1,.2))*.5),(.05,varre(ruido(.8),curva(.8,(0,500),(1,5200)),.2)*np.hanning(int(T*.8))*1.2),(.55,sum(sino(f,1.2,((1,1),(2,.4),(3,.2)),4)*.35 for f in(392,587.3,784,1174.7)))),1.4,.4,8000)
def apaga():return sala(soma((0,seno(curva(.9,(0,392),(1,78)))*env(.9,.01,3)*.7),(0,varre(ruido(.9),curva(.9,(0,3600),(1,200)),.25)*env(.9,.02,3.5)*1.4),(.02,sino(294,.8)*.2)),1.0,.35,3500)
def carga():
    s=1.1;f=curva(s,(0,62),(1,248));return sala(serra(f)*curva(s,(0,0),(.9,.4),(1,0))*.5+seno(f*2*(1+.02*np.sin(2*np.pi*(4+10*t(s)/s)*t(s))))*curva(s,(0,0),(.9,.8),(1,0))*.6+varre(ruido(s),curva(s,(0,300),(1,4200)),.18)*curva(s,(0,0),(.93,1),(1,0))*1.2,.6,.25,5000)
def disparo():return sala(soma((0,estalo(.03,500,5000,1.1)),(0,seno(curva(.38,(0,880),(.15,300),(1,95)))*env(.38,.002,5)*.9),(0,varre(ruido(.4),curva(.4,(0,3800),(1,350)),.4)*env(.4,.003,5)*1.6)),.6,.25,4500)
def feixe():
    s=.75;f=curva(s,(0,1250),(.1,640),(1,520));return sala(serra(f*(1+.012*np.sin(2*np.pi*46*t(s))))*env(s,.003,3)*.35+seno(f*.5)*env(s,.003,3)*.7+varre(ruido(s),f*3.2,.2)*env(s,.002,3.5)*1.4,.7,.25,8000)
def sumico():return sala(soma((0,seno(curva(.34,(0,210),(.6,1300),(1,2400)))*np.hanning(int(T*.34))*.5),(0,varre(ruido(.4),curva(.4,(0,500),(.7,5000),(1,900)),.22)*np.hanning(int(T*.4))*2.2),(.24,baque(150,.18,.9,8)),(.25,sino(1568,.5,((1,1),(2.5,.3)),8)*.14)),.7,.3,7000)
def portal():
    s=2.2;return sala(sum(seno(f*(1+.02*np.sin(2*np.pi*(.7+.3*i)*t(s))))*np.hanning(int(T*s))*.3 for i,f in enumerate((55,82.4,110,164.8,246.9)))+varre(ruido(s),500+420*np.sin(2*np.pi*1.4*t(s))+900*t(s)/s,.2)*np.hanning(int(T*s))*1.6,2,.5,4000)
def encaixa():return sala(soma((0,estalo(.04,600,5000,1.4)),(0,baque(100,.14,1.1,8)),(.05,sino(784,1.1,cai=5)*.3),(.09,sino(1174.7,1.0,cai=5)*.2)),.9,.3,7000)
def renasce():return sala(soma((0,ar(.8,300,2200,5200,.2,.8,.85)),(.25,sum(nota(f,1.6,2.2) for f in(261.6,392,523.3,659.3))*.6),(.25,trinca(1.0,26,4000,13000,.01,.35)),*[(.25+i*.07,sino(f,.9,((1,1),(2,.4)),5)*.22) for i,f in enumerate((1046.5,1318.5,1568,2093,2637))]),1.8,.45,9000)
def sopro_fogo():return sala(soma((0,varre(ruido(.75),curva(.75,(0,350),(.15,1800),(1,300)),.7)*env(.75,.02,3.6)*3),(0,grave(ruido(.7),220)*env(.7,.01,3.5)*2.2),(.05,trinca(.55,18,1500,8000,.012,.6))),.5,.15,4000)
def sopro_vento():return ar(.7,_b(350),_b(1700),_b(420),.2,1.1,.3)+ar(.7,_b(800),_b(3300),_b(900),.12,.5,.35)
def congela():return sala(soma((0,trinca(.6,20,3000,12000,.014,.9)),(0,agudo(ruido(.6),6000)*env(.6,.05,4)*.4),*[(i*.06,sino(f,.5,cai=8)*.18) for i,f in enumerate((2637,3136,3729,4699))]),.7,.25,10000)
def apaga_fogo():return agudo(ruido(.6),1800)*env(.6,.004,4)*(1+.4*np.sin(2*np.pi*17*t(.6)))
def alma():
    s=1.1;f=curva(s,(0,392),(.4,622),(1,294))*(1+.018*np.sin(2*np.pi*5.4*t(s)));return sala((seno(f)*.4+seno(f*1.5)*.2+varre(ruido(s),f*2,.08)*2.2)*np.hanning(int(T*s)),1.6,.55,4000)
def coracao():return grave(soma((0,baque(48,.22,2.2,6)),(.24,baque(42,.26,1.7,6)),(.5,_z(.05))),300)
def gosma():return soma((0,seno(curva(.18,(0,_b(170)),(.4,_b(330)),(1,_b(120))))*env(.18,.006,4)*.9),(.01,passa(ruido(.2),250,1500)*np.abs(np.sin(2*np.pi*19*t(.2)))*env(.2,.006,4)*1.6))
def raizes():return soma((0,trinca(.55,17,250,2600,.035,1.2)),(0,passa(ruido(.55),150,900)*np.hanning(int(T*.55))*.8))
def areia():return passa(ruido(.45),900,6500)*env(.45,.02,4)*(.6+.4*ruido(.45).clip(-1,1))*1.4
def puxa():return soma((0,ar(.38,2200,1400,500,.25,.9,.2)),(0,seno(curva(.34,(0,170),(.7,420),(1,300)))*env(.34,.01,4)*.5),(.28,baque(120,.12,1.,9)))
def corrente():return soma(*[(i*.05+R.uniform(0,.02),fio(R.uniform(1900,3800),.2,.22,14)+np.pad(estalo(.015,2500,9000,.7),(0,int(T*.2)-int(T*.015)))) for i in range(7)])
def respinga():return sala(soma((0,passa(ruido(.5),500,5200)*env(.5,.01,4.5)*1.4),*[(R.uniform(.05,.4),seno(curva(d:=R.uniform(.04,.09),(0,f:=R.uniform(400,1100)),(1,f*1.9)))*env(d,.003,3)*.4) for _ in range(14)]),.4,.15,5000)
# ---------- sinos, moedas, roupa ----------
def sino():pass
exec(compile("def _s(f,s,par=((1,1),(2.76,.5),(5.4,.25),(8.93,.12)),cai=5):return sum(a*seno(f*k,s)*env(s,.002,cai*(1+k*.15)) for k,a in par if f*k<18000)",'s','exec'));sino=_s
def sino_():return sala(soma((0,estalo(.012,900,5000,.6)),(0,sino(293.7,2.4,((.5,.5),(1,1),(1.19,.6),(1.5,.45),(2,.6),(2.74,.3),(3.76,.2)),3)*.6)),1.6,.35,5000)
def sino_longe():
    s=2.2;return sala(sum(seno(f*(1+.003*np.sin(2*np.pi*4*t(s))))*curva(s,(0,0),(.3,1),(1,0))*a for f,a in((587.3,.4),(880,.3),(1174.7,.25),(1760,.12))),2,.6,6000)
def toque():return sala(sino(_b(1396.9,.94),.9,((1,1),(2.0,.5),(3.93,.3),(6.1,.12)),6)*.5+np.pad(estalo(.008,3000,9000,.3),(0,int(T*.9)-int(T*.008))),.9,.35,10000)
def moeda():return soma((0,sino(_b(1975,.97),.25,((1,1),(2.4,.3)),9)*.5),(.055,sino(_b(2637,.97),.5,((1,1),(2.4,.3)),7)*.5))
def veste_metal():return soma((0,fio(_b(1500),.2,.25,13)),(.05,fio(_b(2100),.22,.22,13)),(.12,estalo(.05,800,5000,.9)),(.13,fio(_b(1150),.25,.22,12)),(0,passa(ruido(.25),1200,6000)*np.hanning(int(T*.25))*.5))
def veste_couro():return soma((0,passa(ruido(.22),300,2200)*np.hanning(int(T*.22))*1.2),(.13,estalo(.05,300,2400,1.)))
def salto():return soma((0,ar(.32,260,1100,2000,.35,1.1,.4)),(0,baque(110,.12,.8,9)))
def arranque():return soma((0,ar(.6,_b(400),_b(3000),_b(700),.25,1.3,.2)),(0,baque(85,.2,1.)))
def asas():return soma((0,ar(.22,180,820,260,.6,1.4,.4)),(.24,ar(.24,170,760,230,.6,1.2,.4)))
def morde():return soma((0,estalo(.02,800,5000,1.4)),(0,baque(150,.09,1.,9)),(.05,passa(ruido(.14),300,1700)*env(.14,.005,6)*1.3))
# ---------- vozes ----------
def rugido_(s,g,fundo=1.):return sala(soma((0,rugido_base(s,g)),(0,grave(ruido(s),130)*np.hanning(int(T*s))*1.2*fundo)),1.3,.35,2800)
rugido_base=globals()['rugido']
def rugido():return rugido_(1.5,_b(.95))
def rugido_fera():return soma((0,rugido_(1.0,_b(1.3),.5)),(.0,_z(.1)))
def rugido_fundo():return rugido_(2.0,_b(.58),1.8)
def rosna():
    s=.9;f=curva(s,(0,85),(.5,105),(1,75));return varre(serra(f)*(.6+.4*np.sin(2*np.pi*27*t(s)))+.4*ruido(s),curva(s,(0,500),(.5,950),(1,450)),.5)*np.hanning(int(T*s))*2
def uivo():
    s=2.3;f=curva(s,(0,300),(.18,560),(.65,590),(1,330))*(1+.009*np.sin(2*np.pi*5.2*t(s)));u=(seno(f)+.4*seno(2*f)+.2*seno(3*f)+.08*seno(4*f))*curva(s,(0,0),(.14,.9),(.7,1),(1,0));return sala(u*.5+varre(ruido(s),f*2,.12)*np.hanning(int(T*s))*.7,2,.5,3500)
def fere_pedra():return soma((0,estalo(.04,300,2800,1.5)),(0,baque(_b(95),.13,1.2,9)),(.01,trinca(.14,5,250,2500,.025,.9)))
def fere_metal():return soma((0,estalo(.02,1500,8000,1.3)),(0,fio(_b(820),.45,.45,9)),(0,baque(120,.1,.8,9)))
def fere_fera():
    s=.38;f=curva(s,(0,_b(260)),(.2,_b(430)),(1,190));return varre(serra(f)+.5*ruido(s),curva(s,(0,900),(.25,1700),(1,700)),.45)*env(s,.012,3.5)*2
def fere_inseto():
    s=.3;return passa(np.sign(seno(np.full(int(T*s),_b(46))))*ruido(s),1800,7500)*env(s,.004,4)*1.4+np.pad(estalo(.03,700,4000,1.),(0,int(T*s)-int(T*.03)))
def fere_ave():
    s=.28;f=curva(s,(0,_b(1100)),(.3,_b(1750)),(1,800))*(1+.05*np.sin(2*np.pi*38*t(s)));return varre(serra(f)+.4*ruido(s),f*1.6,.4)*env(s,.006,3.5)*1.6
def fere_fogo():return soma((0,sopro_fogo()[:int(T*.32)]*np.linspace(1,0,int(T*.32))),(0,estalo(.03,900,5000,.8)))
def fere_madeira():return soma((0,estalo(.03,500,3200,1.4)),(0,seno(np.full(int(T*.13),_b(210)))*env(.13,.001,9)*.9),(.03,trinca(.12,4,400,2600,.02,.7)))
def fere_osso():return soma(*[(i*.035,soma((0,estalo(.016,1200,6000,1.1)),(0,seno(np.full(int(T*.07),_b(980)*(1+.12*i)))*env(.07,.001,8)*.4))) for i in range(4)])
def fere_cristal():return sala(soma((0,estalo(.015,3500,12000,1.2)),(0,fio(_b(2900),.4,.3,10)),(.03,fio(_b(4300),.3,.2,12))),.4,.2,11000)
def fere_vazio():
    s=.4;f=curva(s,(0,_b(330)),(1,95));return sala(seno(f)*env(s,.005,4)*.8+varre(ruido(s),f*4,.3)*env(s,.004,4)*1.6,.6,.3,3500)
def cai():
    s=.9;f=curva(s,(0,240),(.2,300),(1,62));return sala(soma((0,varre(serra(f)+.5*ruido(s),curva(s,(0,1200),(1,260)),.5)*env(s,.01,3)*1.8),(.55,baque(62,.3,1.6)),(.56,trinca(.25,7,250,2200,.03,.8))),.7,.25,3000)
def surge():return sala(soma((0,varre(ruido(.8),curva(.8,(0,200),(1,2600)),.3)*curva(.8,(0,0),(.9,1),(1,0))*1.6),(.62,baque(70,.3,1.6)),(.1,seno(curva(.6,(0,90),(1,260)))*np.hanning(int(T*.6))*.5)),.7,.3,3500)
def clique():return soma((0,estalo(.008,1800,7000,.9)),(.004,sino(1320,.09,((1,1),(2.2,.3)),9)*.4))
def pagina():return soma((0,passa(ruido(.2),1800,8000)*curva(.2,(0,0),(.3,1),(.6,.4),(1,0))*1.1),(.17,estalo(.02,900,5000,.7)))
# nome: (função, quantas variações, volume, legenda)
L_=dict(corte_ar=(corte_ar,3,.6,'Lâmina corta o ar|Blade cuts the air'),corte_pesado=(corte_pesado,3,.72,'Arma pesada corta o ar|Heavy weapon swings'),corte_adaga=(corte_adaga,3,.5,'Adaga corta o ar|Dagger cuts the air'),corte_lanca=(corte_lanca,3,.6,'Lança avança|Spear thrusts'),corte_foice=(corte_foice,3,.65,'Foice corta o ar|Scythe cuts the air'),soco_ar=(soco_ar,3,.6,'Punho corta o ar|Fist swings'),cajado_ar=(cajado_ar,2,.55,'Cajado canta|Staff hums'),
 bate_lamina=(bate_lamina,3,.75,'Lâmina acerta|Blade hits'),bate_fraco=(bate_fraco,2,.5,'Golpe fraco|Weak hit'),bate_pesado=(bate_pesado,3,.85,'Golpe pesado|Heavy hit'),bate_soco=(bate_soco,3,.8,'Soco acerta|Punch lands'),bate_critico=(bate_critico,2,.8,'Acerto crítico|Critical hit'),bloqueia=(bloqueia,2,.7,'Golpe bloqueado|Hit blocked'),apara=(apara,2,.8,'Aparo|Parry'),quebra_guarda=(quebra_guarda,1,.8,'Guarda quebra|Guard breaks'),
 crava=(crava,2,.7,'Arma crava|Weapon sticks'),lanca_vai=(lanca_vai,2,.65,'Arma voa|Weapon flies'),lanca_volta=(lanca_volta,1,.65,'Arma volta|Weapon returns'),flecha_sai=(flecha_sai,2,.65,'Flecha sai|Arrow flies'),flecha_bate=(flecha_bate,2,.6,'Flecha acerta|Arrow hits'),explosao=(explosao,2,.9,'Explosão|Explosion'),explosao_pequena=(explosao_pequena,2,.75,'Estouro|Burst'),esmaga=(esmaga,2,.85,'Chão racha|Ground cracks'),esmaga_forte=(esmaga_forte,2,.92,'Chão treme|Ground shakes'),
 pedra=(pedra,2,.65,'Pedra quebra|Stone breaks'),estilhaca=(estilhaca,2,.7,'Algo se estilhaça|Something shatters'),estrondo=(estrondo,2,.9,'Estrondo|Boom'),trovao=(trovao,2,.88,'Trovão|Thunder'),raio_cai=(raio_cai,2,.82,'Raio cai|Lightning strikes'),bigorna=(bigorna,2,.75,'Metal cai|Metal lands'),forja=(forja,1,.65,'Martelo na bigorna|Hammer on anvil'),amola=(amola,1,.5,'Lâmina é amolada|Blade is sharpened'),conjura=(conjura,2,.65,'Magia é conjurada|Spell is cast'),prepara=(prepara,2,.6,'Inimigo prepara um golpe|Enemy readies a strike'),
 espinhos=(espinhos,2,.72,'Espinhos brotam|Spikes rise'),acende=(acende,1,.65,'Poder acende|Power ignites'),apaga=(apaga,1,.65,'Poder se apaga|Power fades'),carga=(carga,1,.65,'Energia se junta|Energy gathers'),disparo=(disparo,2,.7,'Magia dispara|Spell fires'),feixe=(feixe,1,.68,'Feixe dispara|Beam fires'),sumico=(sumico,2,.6,'Alguém some|Someone vanishes'),portal=(portal,1,.65,'Portal vibra|Portal hums'),encaixa=(encaixa,1,.7,'Peça encaixa|Piece clicks in'),renasce=(renasce,1,.75,'Força renovada|Strength renewed'),
 sopro_fogo=(sopro_fogo,2,.72,'Fogo sopra|Fire blows'),sopro_vento=(sopro_vento,2,.6,'Vento sopra|Wind blows'),congela=(congela,2,.6,'Gelo se forma|Ice forms'),apaga_fogo=(apaga_fogo,1,.45,'Fogo se apaga|Fire goes out'),alma=(alma,2,.5,'Alma sussurra|Soul whispers'),coracao=(coracao,1,.8,'Coração bate|Heart beats'),gosma=(gosma,2,.6,'Veneno borbulha|Poison bubbles'),raizes=(raizes,1,.65,'Raízes se movem|Roots move'),areia=(areia,2,.5,'Areia se mexe|Sand shifts'),puxa=(puxa,1,.6,'Algo puxa|Something pulls'),corrente=(corrente,1,.6,'Corrente balança|Chain rattles'),respinga=(respinga,2,.6,'Água respinga|Water splashes'),
 sino=(sino_,1,.7,'Sino toca|Bell rings'),sino_longe=(sino_longe,1,.5,'Som ecoa|Sound echoes'),toque=(toque,2,.5,'Cristal toca|Crystal chimes'),moeda=(moeda,2,.45,'Moeda tilinta|Coin jingles'),veste_metal=(veste_metal,2,.55,'Metal se ajeita|Metal shifts'),veste_couro=(veste_couro,1,.5,'Couro se ajeita|Leather shifts'),salto=(salto,2,.55,'Salto|Leap'),arranque=(arranque,1,.65,'Arranque|Dash'),asas=(asas,2,.6,'Asas batem|Wings flap'),morde=(morde,2,.7,'Mordida|Bite'),
 rugido=(rugido,2,.85,'Rugido|Roar'),rugido_fera=(rugido_fera,2,.8,'Fera ruge|Beast roars'),rugido_fundo=(rugido_fundo,1,.88,'Rugido profundo|Deep roar'),rosna=(rosna,2,.6,'Rosnado|Growl'),uivo=(uivo,2,.6,'Uivo|Howl'),fere_pedra=(fere_pedra,2,.65,'Pedra é ferida|Stone is hurt'),fere_metal=(fere_metal,2,.6,'Armadura é atingida|Armor is struck'),fere_fera=(fere_fera,3,.6,'Fera é ferida|Beast is hurt'),fere_inseto=(fere_inseto,2,.55,'Casca é ferida|Shell is hurt'),fere_ave=(fere_ave,2,.5,'Ave é ferida|Bird is hurt'),fere_fogo=(fere_fogo,2,.6,'Chama é ferida|Flame is hurt'),fere_madeira=(fere_madeira,2,.65,'Madeira é ferida|Wood is hurt'),fere_osso=(fere_osso,2,.55,'Ossos chacoalham|Bones rattle'),fere_cristal=(fere_cristal,2,.55,'Cristal é ferido|Crystal is hurt'),fere_vazio=(fere_vazio,2,.65,'Sombra é ferida|Shadow is hurt'),
 cai=(cai,2,.7,'Monstro cai|Monster falls'),surge=(surge,1,.7,'Monstro surge|Monster appears'),clique=(clique,1,.35,'Clique|Click'),pagina=(pagina,2,.45,'Página vira|Page turns'))
if _n=='__main__':
    for f in os.listdir(SAI):
        if '-' in f:os.remove(SAI+f)
    for n,(f,k,v,_) in L_.items():
        for i in range(1,k+1):
            x=np.asarray(f(),float);salva(f'{n}-{i}',x,v)
