// Original Critter Trail art data and painted details. See LICENSE-ASSETS.

const rgb = hex => [0, 2, 4].map(i => parseInt(hex.slice(i, i + 2), 16));
const shade = (color, delta) => color.map(c => Math.min(255, Math.max(0, c + delta)));
const palette = Object.fromEntries(Object.entries({
  dune:'bc8858', sandBand:'664637', sandScale:'e2c58b', amber:'efad42', fang:'f6e7bc',
  shell:'cb5540', ridge:'f08859', claw:'dd664a', leg:'a74139', joint:'763a37',
  eye:'241e29', glint:'fff3cd', stalk:'eb8f62',
  fur:'a66442', velvet:'b67750', cream:'eac796', muzzle:'826050', nose:'3d2930',
  hoof:'47373a', antler:'a88a6d', antlerTip:'c4a487', ear:'cf8d7f',
  scales:'e6e6e6', crest:'c2c2c2', pads:'b5b5b5', turret:'ebebeb',
  golden:'db9a56', goldTop:'ecb276', biscuit:'fff0cb', paws:'dca18e', pink:'d87c83',
  rust:'bb5a36', ring:'ec9361', mask:'f8e6c7', umber:'4d302d', shrew:'6c6a57', moss:'63825a', dew:'a5dba5',
  sand:'d6a074', belly:'f3d5ab', clay:'a84738', ember:'f2a056', frost:'d5e2e9', slate:'475367', ice:'a5bacb',
  badgerStripe:'687b93', badgerIris:'4c91a5', badgerPupil:'131d2a', badgerGlint:'e5ffff',
}).map(([key, hex]) => [key, rgb(hex)]));
const box = (x,y,z,w,h,d,mat,detail = '') => ({x,y,z,w,h,d,mat,detail});
const part = (parent, name, pivot, boxes = [], rotation = [0,0,0]) => ({ parent, name, pivot, boxes, rotation });
const sides = [['l', -1], ['r', 1]];

const crab = [
  part('root', 'body', [0,20,0], [box(-6,-3,-4,12,5,8,'shell','carapace'), box(-5,-4,-3,10,1,6,'ridge'),
    box(-4,2,-3,8,1,6,'joint'), box(-3,-1,-5,6,2,1,'claw')]),
];
for (const [s, sign] of sides) {
  crab.push(part('body', `eye_${s}`, [sign*3.1,-2.7,-3.6], [box(-.5,-2,-.5,1,2,1,'stalk'),
    box(-1,-3,-1,2,1,2,'eye','shine')], [0,0,sign*.17]));
  crab.push(part('body', `arm_${s}`, [6*sign,0,-3], [box(sign<0?-3:0,-1,-1,3,2,2,'leg')], [0,sign*.65,0]));
  crab.push(part(`arm_${s}`, `claw_${s}`, [sign*2.8,-.49,0], [box(-2,-1.5,-2,4,3,4,'claw'),
    box(-2,-1,-4,1,2,2,'ridge'), box(1,-1,-5,1,2,3,'claw'), box(0,-1,-5,1,1,1,'claw')], [0,-sign*.64,0]));
  for (let i=0;i<4;i++) {
    crab.push(part('body', `leg_${s}${i}`, [sign*5.6,1,-1.5+i*1.37], [box(sign<0?-3:0,-.5+i*.01,-.5,3,1,1,'leg')], [0,sign*(i-1.55)*.26,sign*.37]));
    crab.push(part(`leg_${s}${i}`, `tip_${s}${i}`, [sign*2.5,.05,0], [box(sign<0?-2:0,0,-.49,2,1,1,'joint')], [0,0,sign*.55]));
  }
}

const deer = [
  part('root','body',[0,10,1],[box(-4,-4,-6,8,8,13,'fur','spots'), box(-3,3,-5,6,2,11,'cream'),
    box(-3,-3,5,6,6,3,'velvet'), box(-2,-1.01,7.01,4,4,1,'cream')]),
  part('body','tail',[0,-1,7.8],[box(-1.5,-1,0,3,2,3,'fur'), box(-1,-.5,2,2,1,2,'cream')],[-.39,0,0]),
  part('body','neck',[0,-1,-4.7],[box(-2.5,-8,-2,5,10,5,'velvet'), box(-1.5,-6.01,-2.6,3,8,1,'cream')],[-.32,0,0]),
  part('neck','head',[0,-7.2,-.85],[box(-3,-3,-4,6,5,5,'fur','deer_face'), box(-2,-.5,-7,4,3,4,'muzzle','deer_muzzle'),
    box(-1.5,-.65,-7.4,3,1,1,'nose')],[.23,0,0]),
];
for (const [s, sign] of sides) {
  deer.push(part('head',`ear_${s}`,[sign*2.7,-2,0],[box(sign<0?-4:0,-1,-.8,4,2,2,'fur'),
    box(sign<0?-3.5:.5,-.45,-.95,3,1,1,'ear')],[0,sign*-.21,sign*-.44]));
  deer.push(part('head',`antler_${s}`,[sign*2,-2.8,.3],[box(-.5,-5,-.5,1,5,1,'antler'),
    box(sign<0?-.51:-.49,-6.5,.3,1,3,1,'antlerTip')],[.38,0,sign*.31]));
  deer.push(part(`antler_${s}`,`tine_${s}`,[0,-2.65,0],[box(-.5,-3,-.5,1,3,1,'antlerTip')],[-.85,0,sign*.22]));
  for (const [key,z] of [['fore',-4.1],['hind',5.3]]) {
    const leg = `${key}_${s}`;
    deer.push(part('body',leg,[sign*2.55,1,z],[box(-1.5,-1,-1.5,3,6,3,'fur')]));
    deer.push(part(leg,`hoof_${leg}`,[0,3.65,0],[box(-1,0,-1,2,7,2,'velvet'),box(-1,7,-1.25,2,2,3,'hoof')]));
  }
}

const hamster = [
  part('root','body',[0,21,0],[box(-4,-4,-3,8,6,8,'golden','hamster_body'),box(-3,1,-2,6,2,6,'biscuit'),
    box(-3.51,-4.99,-2,7,2,6,'goldTop'),box(-1,.01,4.5,2,2,2,'paws')]),
  part('body','head',[0,-1.5,-2.7],[box(-3.5,-3.5,-3,7,5,4,'goldTop','hamster_face'),
    box(-1.5,.1,-4,3,2,2,'biscuit'),box(-.5,-.35,-4.4,1,1,1,'pink'),box(-.5,.8,-4.45,1,1,1,'nose')]),
];
for (const [s, sign] of sides) {
  hamster.push(part('head',`ear_${s}`,[sign*2.6,-2.9,0],[box(-1,-2,-.5,2,3,2,'golden'),
    box(-.5,-1.5,-.7,1,2,1,'pink')],[0,0,-sign*.27]));
  hamster.push(part('head',`cheek_${s}`,[sign*2.4,-.2,-2.4],[box(-1,-.6,-1,2,2,2,'biscuit','cheek')]));
  for (const [key,z] of [['fore',-2.25],['hind',2.85]])
    hamster.push(part('body',`${key}_${s}`,[sign*2.4,1.1,z],[box(-1,0,-1.5,2,2,3,'paws')]));
}

// Neutral-valued scale textures are multiplied by the live environment color in PetModel.
const chameleon = [
  part('root','body',[0,16.9,0],[box(-3,-4.8,-5,6,7,10,'scales','cham_trunk'),
    box(-2,-6,-3.9,4,2,8,'crest','cham_ridge')]),
  part('body','head',[0,-2.9,-4.2],[box(-2.85,-3.4,-4.2,6,5,5,'scales','cham_face'),
    box(-2.25,-5.6,-1.8,4,3,3,'crest','cham_ridge'), box(-1.65,-6.7,-.24,3,2,2,'crest')],[-.06,0,0]),
  part('body','tail_base',[0,.6,4.2],[box(-1.5,-1.5,0,3,3,4,'scales','cham_bands')],[-.16,0,0]),
  part('tail_base','tail_arc',[0,0,3.2],[box(-1.25,-1.24,-.2,3,2,3,'scales','cham_bands')],[.82,0,0]),
  part('tail_arc','tail_top',[.10,-.15,2.52],[box(-1,-1,-.25,2,2,3,'scales','cham_bands')],[1.05,0,0]),
  part('tail_top','tail_loop',[0,0,2.35],[box(-.83,-.85,-.35,2,2,3,'scales','cham_bands')],[1.15,0,0]),
  part('tail_loop','tail_turn',[0,0,2.05],[box(-.60,-.50,-.25,1,1,2,'crest','cham_bands')],[1.14,0,0]),
  part('tail_turn','tail_tip',[0,0,1.5],[box(-.5,-.4,-.25,1,1,2,'crest','cham_bands')],[.85,0,0]),
];
for (const [s, sign] of sides) {
  chameleon.push(part('head',`eye_${s}`,[sign*2.60,-1.63,-2.65],
    [box(-1.05,-1.50,-1.3,2,3,3,'turret',`cham_eye_${s}`)], [0,-sign*.18,0]));
  for (const [key,z] of [['fore',-3.1],['hind',3.0]]) {
    const leg = `${key}_${s}`;
    chameleon.push(part('body',leg,[sign*2.55,1.25,z],
      [box(-1,-.7,-1,2,4,2,'scales')],[key==='fore'?-.40:.32,0,-sign*.54]));
    chameleon.push(part(leg,`paw_${leg}`,[sign*.32,2.85,.08],
      [box(-.9,0,-.8,2,3,2,'crest'), box(-1.10,2.04,-2.27,1,1,2,'pads'),
        box(.45,2.03,-1.98,1,1,2,'pads')],[key==='fore'?.32:-.74,0,sign*.48]));
  }
}

// Sculpted as a linked, tapered spine rather than a rigid bar. Boxes overlap on
// rounded joints, but the jaw is a separate hinge with a small clearance at rest.
const snake = [
  part('root','body',[0,21.75,0],[box(-2.5,-2.5,-3,5,4,7,'dune','snake_scales')]),
  part('body','neck',[0,-.23,-2.1],[box(-1.94,-1.67,-5,4,3,6,'dune','snake_scales')],[-.70,0,0]),
  part('neck','head',[0,-.35,-4.3],[box(-2.07,-2.6,-3.5,4,3,5,'dune','snake_face'),
    box(-1.96,-1.7,-5.26,4,2,2,'sandBand','snake_nose'),
    box(-1.36,.19,-4.59,1,1,1,'fang'),box(.43,.24,-4.55,1,1,1,'fang')],[.58,0,0]),
  part('head','jaw',[0,.77,.42],[box(-1.99,-.22,-5.34,4,1,5,'sandScale')]),
];
const linkWidths = [5,4,4,3,3,2,1];
const linkRise = [-.07,.08,.06,.58,.06,.08,.55];
for (const [i,w] of linkWidths.entries()) {
  const h=i<3?3:(i<6?2:1);
  const tilt = [.31,.39,.12,-.38,-.46,-.16,.31][i];
  snake.push(part(i===0?'body':`link_${i-1}`,`link_${i}`,[0,linkRise[i],i===0?3.15:3.06],
    [box(-w/2+.012*i,.95-h,-.86, w,h,5,'dune','snake_scales')], [0,tilt,0]));
}

const red_panda = [
  part('root','body',[0,16.5,0],[box(-4.5,-3,-5,9,7,11,'rust','dark_belly')]),
  part('body','head',[0,-1,-4.4],[box(-4,-4,-5,8,7,6,'rust','panda_face'),
    box(-2,-.5,-6.5,4,3,2,'mask'),box(-1,0,-7.15,2,1,1,'umber')]),
  part('body','tail',[0,-.9,5.2],[box(-2.5,-2.5,0,5,5,9,'rust','tail_ring')],[-.20,0,0]),
  part('tail','tail_tip',[0,0,8.8],[box(-2,-2,0,4,4,6,'rust','tail_ring'),box(-1.5,-1.5,5.8,3,3,2,'umber')],[-.26,0,0]),
];
const dewback_shrew = [
  part('root','body',[0,20.5,0],[box(-3,-2,-3.5,6,4,7,'shrew'),box(-2.5,-3,-3,5,2,6,'moss','dew_dots')]),
  part('body','head',[0,.01,-3.2],[box(-2,-2,-2.5,4,4,3,'shrew','small_face'),
    box(-1.5,-.6,-4.4,3,2,2,'shrew'),box(-.5,.1,-5.1,1,1,1,'pink')]),
  part('body','tail',[0,.75,3.2],[box(-.5,-.5,0,1,1,6,'shrew')],[-.16,0,0]),
];
const kilncrest_jerboa = [
  part('root','body',[0,16.5,0],[box(-2.5,-3,-2.5,5,6,5,'sand'),box(-2,-1.5,-3.2,4,4,1,'belly')]),
  part('body','head',[.01,-3.5,-1.5],[box(-2.5,-3.5,-3,5,5,4,'sand','small_face'),
    box(-1.5,-1,-4,3,2,1,'belly'),box(-.5,-.7,-4.7,1,1,1,'umber'),
    box(-1.5,-4.5,-2.2,3,2,3,'clay','embers'),box(-.5,-5.5,-1.6,1,1,2,'clay','embers')]),
  part('body','tail',[0,1.5,2],[box(-.5,-.5,0,1,1,9,'sand')],[.21,0,0]),
  part('tail','tail_tip',[0,0,8.5],[box(-1,-1,0,2,2,3,'clay')],[-.39,0,0]),
];
const frostclaw_badger = [
  part('root','body',[0,17.5,0],[box(-5,-3.5,-5.5,10,7,12,'frost','slate_belly'),box(-4,-2,6,8,5,2,'ice')]),
  part('body','head',[0,-.25,-4.5],[box(-3.5,-3.5,-4.75,7,6,6,'frost','badger_face'),
    box(-2.05,-.24,-6.15,4,3,2,'frost','badger_muzzle'),box(-1,.25,-6.85,2,1,1,'slate','badger_nose')]),
  part('body','tail',[0,-.75,7.25],[box(-1.5,-1.5,0,3,3,3,'ice')],[-.55,0,0]),
];
for (const [s, sign] of sides) {
  red_panda.push(part('head',`ear_${s}`,[sign*2.85,-3.5,-.85],[box(-1.5,-2,-.5,3,3,2,'mask','dark_ear')],[0,0,sign*.23]));
  red_panda.push(part('body',`fore_${s}`,[sign*2.9,1.5,-3.6],[box(-1.5,0,-1.8,3,6,3,'umber')]));
  red_panda.push(part('body',`hind_${s}`,[sign*2.9,1.5,3.55],[box(-1.5,0,-1.65,3,6,3,'umber')]));
  dewback_shrew.push(part('head',`ear_${s}`,[sign*1.7,-1.35,-.4],[box(-.75,-1.25,-.5,2,2,1,'moss')],[0,0,sign*.43]));
  dewback_shrew.push(part('body',`fore_${s}`,[sign*2,1.5,-2.4],[box(-.75,0,-.8,2,2,2,'shrew')]));
  dewback_shrew.push(part('body',`hind_${s}`,[sign*2,1.5,2.25],[box(-.75,0,-.8,2,2,2,'shrew')]));
  kilncrest_jerboa.push(part('head',`ear_${s}`,[sign*2,-2.1,.1],[box(-.75,-6,-.6,2,6,2,'sand','dark_ear')],[-.21,0,sign*.23]));
  kilncrest_jerboa.push(part('body',`fore_${s}`,[sign*2.1,-.45,-2],[box(-.65,0,-1,1,3,2,'sand')],[-.5,0,0]));
  kilncrest_jerboa.push(part('body',`hind_${s}`,[sign*2,1.5,1.15],[box(-1.2,-.55,-1.16,2,4,2,'sand')]));
  kilncrest_jerboa.push(part(`hind_${s}`,`shin_${s}`,[0,3,0],[box(-.85,-.32,-.8,2,3,2,'sand')]));
  kilncrest_jerboa.push(part(`shin_${s}`,`foot_${s}`,[0,3,0],[box(-1,0,-2.65,2,1,3,'belly','jerboa_toes')]));
  frostclaw_badger.push(part('head',`ear_${s}`,[sign*2.7,-2.8,0],[box(-1,-1.2,-.55,2,2,2,'slate','badger_ear')]));
  frostclaw_badger.push(part('body',`fore_${s}`,[sign*3.35,1.6,-3.6],[box(-1.5,0,-1.8,3,4,3,'slate'),box(-2,2.9,-3.2,4,2,3,'ice','claws')]));
  frostclaw_badger.push(part('body',`hind_${s}`,[sign*3.4,1.6,3.7],[box(-1.5,-1.1,-1.8,3,4,3,'slate'),box(-1.5,2.9,-2.55,3,2,2,'ice')]));
}
export const models = { crab, deer, hamster, chameleon, snake, red_panda, dewback_shrew, kilncrest_jerboa, frostclaw_badger };

export function paintModelPixel(u, v, w, h, material, side, detail, x, y) {
  const base = palette[material];
  const grain = ((x*13+y*19+(u+x)*(v+y)) % 9) - 4;
  let color = shade(base, { top:9, bottom:-25, front:0, back:-9, left:-6, right:-12 }[side] + grain);
  if (detail === 'carapace') {
    if (side === 'top') {
      if (x===0 || x===w-1 || y===0 || y===h-1) color=shade(base,-20);
      if (y===1 && x>1 && x<w-2) color=palette.ridge;
      if ((x===2 || x===w-3) && (y===3 || y===4)) color=shade(base,24);
    } else if (y===0) color=shade(base,18);
  }
  if (detail === 'tail_ring' && side !== 'front' && side !== 'back'
      && (side === 'left' || side === 'right' ? x : y)%4<2) color=shade(palette.ring, grain-4);
  if (detail === 'dark_belly' && side !== 'top' && y>=h-2) color=shade(palette.umber, grain);
  if (detail === 'slate_belly' && side !== 'top' && y>=h-2) color=shade(palette.slate, 15+grain);
  if (detail === 'dark_ear' && side === 'front' && y>0 && x===1) color=palette.umber;
  if (detail === 'panda_face' && side === 'front') {
    if ((x<2 || x>=w-2) && y>0) color=y===3 && (x===1 || x===w-2)?palette.eye:palette.mask;
  }
  if (detail === 'dew_dots' && side === 'top' && (x+2*y)%5===0) color=palette.dew;
  if (detail === 'small_face' && (side==='front' && y===1 && (x===0 || x===w-1)
      || (side==='left' || side==='right') && x===1 && y===1)) color=palette.eye;
  if (detail === 'embers' && (x+y)%3===0 && (side==='front' || side==='top')) color=palette.ember;
  if (detail === 'jerboa_toes' && side==='front') color=shade(base, x===0?-24:-10);
  if (detail === 'badger_face') {
    const ink = {s:palette.badgerStripe,b:palette.badgerIris,i:palette.badgerPupil,g:palette.badgerGlint};
    if (side==='front') {
      const mask = ['.s...s.','sig.gis','sib.bis','ss...ss','s.....s','.......'];
      color = ink[mask[y][x]] ?? color;
    } else if (side==='left' || side==='right') {
      const fromSnout = side==='left'?w-1-x:x;
      const mask = ['.sss..','giss..','bisss.','sss...','s.....','......'];
      color = ink[mask[y][fromSnout]] ?? color;
    } else if (side==='top' && (x===1 || x===w-2)) color=shade(palette.badgerStripe, 21+grain);
  }
  if (detail === 'badger_ear' && side==='front' && y===1) color=palette.ice;
  if (detail === 'badger_muzzle' && side==='front' && (y===1 && (x===0 || x===w-1) || y===h-1 && x===1)) color=palette.badgerStripe;
  if (detail === 'badger_nose' && side==='top' && x===0) color=palette.badgerStripe;
  if (detail === 'claws' && side==='front' && x%2===0) color=palette.frost;
  if (detail === 'spots' && (side==='left' || side==='right') && y>0 && y<5 && (x+2*y)%4===1) color=palette.cream;
  if (detail === 'deer_face' && ((side === 'front' && (x===0 || x===5)) ||
      (side === 'left' && x===1) || (side === 'right' && x===w-2))) {
    if (y===1) color=palette.eye;
    if (y===2) color=palette.cream;
  }
  // Paint the chin into the muzzle UVs: a second cuboid here z-fights with its side faces.
  if (detail === 'deer_muzzle' && (side === 'bottom' || (side !== 'top' && y === h-1))) {
    color=shade(palette.cream, (side === 'bottom' ? -25 : -8) + grain);
  }
  if (detail === 'hamster_body' && (side==='left'||side==='right'||side==='back') && y>3+x%3*.5) color=palette.biscuit;
  if (detail === 'hamster_face' && side==='front') {
    if ((x===1||x===5) && (y===1||y===2)) color=y===1?palette.eye:shade(palette.eye,16);
    if (y===3 && (x===0||x===6)) color=palette.biscuit;
  }
  if (detail === 'cham_trunk' && (side==='left' || side==='right')) {
    // Alternating shoulder stripes plus a pale dotted lateral line.
    if ((x + Math.floor(y/2)) % 3 === 1) color=shade(base,-38+grain);
    if (y===h-2 && x%2===0) color=shade(base,22+grain);
  }
  if (detail === 'cham_ridge' && (side==='left' || side==='right') && y===0 && x%2===0) color=shade(base,32);
  if (detail === 'cham_bands' && ((side==='left'||side==='right') ? x%3===0 : y%3===0)) color=shade(base,-38+grain);
  if (detail === 'cham_face' && side!=='top' && side!=='bottom' && y===h-2) color=shade(base, x%3===0?-76:-48);
  if (detail.startsWith('cham_eye_')) {
    const outer = detail.endsWith('_l') ? side==='left' : side==='right';
    const iris = outer && y===1 && (x===0 || x===1) || side==='front' && y===1 && x===(detail.endsWith('_l')?0:1);
    if (iris) color=outer && x===1 ? palette.eye : shade(base,-94);
    if (outer && y===0 && x===1) color=[255,255,255];
  }
  if (detail === 'snake_scales') {
    if (side === 'top' && ((y + Math.abs(x - Math.floor(w/2))) % 4 <= 1)) color=shade(palette.sandBand,grain);
    else if (side === 'bottom') color=shade(palette.sandScale,-18+grain);
    else if ((side==='left'||side==='right') && y===h-1) color=shade(palette.sandScale,-22+grain);
    else if ((side==='left'||side==='right') && (x+y)%4<=1) color=shade(palette.sandBand,grain);
  }
  if (detail === 'snake_face') {
    if ((side==='left'||side==='right') && y===1 && x<3) color=x===1?palette.eye:palette.amber;
    if ((side==='left'||side==='right') && y===h-1) color=shade(palette.sandScale,-12+grain);
    if (side==='top' && y===1+Math.abs(x-1)) color=shade(palette.sandBand,10+grain);
  }
  if (detail === 'snake_nose' && side==='front' && y===0 && (x===0||x===w-1)) color=palette.eye;
  if (detail === 'shine' && (side==='top'||side==='front') && x===0 && y===0) color = shade(palette.glint,-35);
  if (detail === 'cheek' && side==='front' && x===0 && y===1) color=shade(palette.paws,9);
  return color;
}

export const icons = {
  bamboo_berry_bite: ['......KGK','.....KGxK','..KKKGxK','.KRRKGK','KRSRRK','KRRPK','.KKK'],
  bamboo_fruit_bowl: ['.....KGK','..KKKGxK','.KRSRGWK','KGRWWWGGK','KXXSSSXXK','.KXXXXXK','..KKKKK'],
  bamboo_spinner: ['.....KGGK','....KGxK','..KKGWK','.KGGxKK','KGxKKGK','KKKKGxK','..KGxK','..KKK'],
  dew_sugar_seed: ['...KCK','..KCWCK','.KCWGCK','KCGGCK','KGGxK','.KxK','..K'],
  berry_grain_bowl: ['....KK.K','..KRSKKRK','.KRPSSWPK','KWWSSSWWK','KXXSSSXXK','.KXXXXXK','..KKKKK'],
  moss_puff: ['...KKKK','..KGCCGK','.KGWGxGGK','KxCGGxCGK','KGxGGxGGK','.KxGxxGK','..KKKKK'],
  toasted_seeds: ['..KSK...K','.KSWK.KSK','KXSK.KSXK','KXKK.KXK','.KXKKXK','..KKKK'],
  melon_root_platter: ['...KRRK','..KRSRGK','.KGGKRRRK','KGPXRWRGK','KXXSSSXXK','.KXXXXXK','..KKKKK'],
  clay_rattle: ['..KRRK','..KRSRK','.KRRXRRK','.KRRRRK','..KXKK','..KSK','..KXK','..KKK'],
  snowberry_crunch: ['....KCK','...KCWCK','..KCRWCK','.KCPRCCK','KCRPCCK','KCCCCK','.KKKK'],
  winter_fruit_platter: ['..KRRK.K','..KRRGKKGK','.KRRWWSSK','KWCWWWWSCK','KBBBCCCBBK','.KBBBBBBK','..KKKKKK'],
  spruce_roller: ['...KKKKK','..KXXSSXK','.KXXKSXSK','KXKKXKXSK','KXSKKKXK','.KXXSSXK','..KKKKK'],
  kiln_crest_chip: ['..KRRK','..KRSRK','.KRSXRK','KRSXRRK','KXRRXK','.KXXK','..KK'],
  raw_crab: ['........KKK','......KKPPK','....KKPWWPK','...KPWWPPK','..KPPWWPK','.KPPWWPK','KPPWPPK','KSPPPK','.KKKK'],
  cooked_crab: ['........KKK','......KKRRK','....KKRSSRK','...KRSWWRK','..KRSWSRK','.KRSWSRK','KRSRSRK','KARRRK','.KKKK'],
  crab_shell: ['...KKKKK','..KSSSSAK','.KSAARAAAK','KSAARRAAARK','KAARRARAARK','.KARARARK','..KKAKKK','...KKK'],
  foraged_seeds: ['....KKK','..KKSWK.KK','.KXXSK.KGWK','KXSKK.KGxK','.KKK.KxxK','...KK.KK','..KSWK','...KK'],
  sandband_scale: ['....KKK','...KSWK','..KXWSK','.KXWWSK','KXXWSXK','KXWSXK','KXSSK','.KKK'],
  crab_helmet: ['..K.....K','..KK...KK','..KAKKKAK','..KSRRRSK','.KSARARASK','.KARRRRRAK','KAWRRRRWAK','KARKKKKRAK','.KRK..KRK','..KK..KK'],
  crab_chestplate: ['..KK.....KK','.KAAK...KAAK','KSAARKKKRSAKK','KARRRRSRRRRAK','.KKARRRRAKK','...KARRRAK','...KSARASK','...KRRRRRK','...KARRAK','....KKKK'],
  crab_leggings: ['.KKKKKKKKK','.KARRSRRAK','.KSRRRRRSK','.KAARKRAAK','.KARRKRRAK','.KSRK.KRSK','.KARK.KRAK','.KRRK.KRRK','.KKK...KKK'],
  crab_boots: ['..KKK.KKK','..KAK.KAK','..KRK.KRK','..KSK.KSK','.KRKK.KKRK','KAARK.KRAAK','KRRRK.KRRRK','KKKKK.KKKKK'],
  egg_morsel: ['...KKK','..KWWWK','..KWSSK','.KWSSSWK','KWSSSSWWK','KWSSSWWK','.KWWWXK','..KKKK'],
  hunter_platter: ['...KK..KK','..KRRKKWSK','.KRRXKWWSK','KWRRKSWWKK','KXSSSSSSXK','.KXXXXXXK','..KKKKKK'],
  rattle_rope: ['..KKK.KK','.KXWSKXSK','KXSSWKXK','KXXSXKSK','.KKKKKXK','....KXK','...KSK','..KXK','..KK'],
  snake_venom: ['..KKKK','..KSSK','...KK','..KCCK','.KCWWCK','KCWGGxCK','KCWGxGCK','KCGxGGCK','.KCCCCK','..KKKK'],
  kelp_bite: ['.K....K','KxK..KxK','KxGK.KxK','.KGK.KxK','..KxKGK','..KxKxK','...KxxK','...KKK'],
  shellfish_platter: ['.....KRRK','...KRRRRRK','..KRSWSRRK','.KRRRRSRRRK','KGGKRRRKKGGK','KWWGGGGGWWWK','.KWWWWWWWWK','..KKKKKKKK'],
  tide_ball: ['...KKKK','..KCCBBK','.KCCCBBBK','KCCWWBBBBK','KWWBBWWBBK','KBBWBBCWBK','.KBBBBBBK','..KKKKKK'],
  apple_slice: ['.....KK','....KWCK','...KWWWRK','..KWWWWRRK','.KWWWWSRRK','KXWWWSRRK','KWWWSRRK','.KRRRRK','..KKKK'],
  orchard_mash: ['...KGGK','..KRRGK','..KWWRRK','.KWWWXWWRK','KWWRRWWWWWK','KXXXXXXXXXK','.KXSSSSSXK','..KKKKKKK'],
  willow_ring: ['...KKKKK','..KXXSXXK','.KXSKKKXXK','KXXK...KXXK','KXSK...KXSK','KXXK...KXXK','.KXSKKKXXK','..KXXSXXK','...KKKKK'],
  seed_cluster: ['....KK','...KSWK','..KXWK.KK','.KWXK.KWSK','KXWK.KXWK','KXXKKXWK','.KKKXWK','...KXK','....K'],
  grain_porridge: ['...KSK..K','..KWSKKKK','KWWWWPSWWK','KWWWSWPWWK','KXXXXXXXXK','.KXSSSSXK','..KKKKKK'],
  berry_lure: ['...K.GKK','..KGKGGK','..KXGKK','..KRRK.KK','.KWRRKRPWK','KRRRPWRPRK','KRRPRRRRK','.KRRKRRK','..KK.KK'],
  honeyfruit_bowl: ['...KSSSK','..KSWWSK','.KGSXWGK','KWWRRWRWKK','KXSSSSSSXK','.KXXSSXXK','..KKKKKK'],
  vine_knot: ['..KKK..KK','..KGGKKGxK','.KxGSGGxGK','KGGSKxKGK','KxKGGxKxK','.KxKGSKK','..KGGxKK','..KxKKxK','...KK.KK'],
  chew_block: ['...KKKKK','..KSSPWSK','.KSSPWWXK','KXSPWXWXK','KXKWXKXXK','KXXKXXXK','KXXWXXK','.KXXXK','..KKK'],
};
export const iconColors = { K:'392c36', W:'fff0c1', X:'b87545', S:'efb867', R:'dc5451', G:'6eb67b',
  x:'25836e', B:'357eaa', C:'6bd2ce', P:'ca697d', A:'a83938' };
export const venomIcon = ['....KKKK','...KGWxGK','..KGWGGxGK','..KGKGKGxK','..KGGGGGxK','...KSKSKK','...KSKSK','...K.K.K'];
export const logo = ['...KKK..KKK','..KRRRK.KRRRK','...KRK...KRK','.KKKXXKKKXXKKK','KRRXKKSKSKKXRRK','.KKRRRRRRRRRKK','..KRRWRRWRRK','...KRRRRRRK','..KKKKKKKKKK','..K.K....K.K'];
