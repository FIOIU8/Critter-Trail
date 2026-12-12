import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';
import { gzipSync } from 'node:zlib';

const u8 = n => Buffer.from([n]);
const i32 = n => { const b = Buffer.alloc(4); b.writeInt32BE(n); return b; };
const str = s => { const b = Buffer.from(s); return Buffer.concat([Buffer.from([0,b.length]),b]); };
const list = (type, items) => Buffer.concat([u8(type),i32(items.length),...items]);
const tag = (type, name, payload) => Buffer.concat([u8(type),str(name),payload]);
const compound = (...tags) => Buffer.concat([...tags,u8(0)]);
const ints = values => list(3,values.map(i32));
const blocks = [];
const size = [9,5,7];
for (let y=0; y<size[1]; y++) for (let z=0; z<size[2]; z++) for (let x=0; x<size[0]; x++) {
  const wall = y < 3 && (x===0 || x===size[0]-1 || z===0 || z===size[2]-1);
  blocks.push(compound(tag(9,'pos',ints([x,y,z])),tag(3,'state',i32(y===0 || wall ? 0 : 1))));
}
const file = 'src/gameTest/resources/data/crittertrail/structure/care_pen.nbt';
mkdirSync(dirname(file),{recursive:true});
writeFileSync(file,gzipSync(tag(10,'',compound(tag(3,'DataVersion',i32(3955)),tag(9,'size',ints(size)),
  tag(9,'palette',list(10,['stone','air'].map(name=>compound(tag(8,'Name',str(`minecraft:${name}`)))))),
  tag(9,'blocks',list(10,blocks)),tag(9,'entities',list(10,[]))))));
