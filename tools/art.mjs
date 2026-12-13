// SPDX-License-Identifier: Apache-2.0
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { dirname } from 'node:path';
import { deflateSync } from 'node:zlib';
import { iconColors, icons, logo, models, paintModelPixel, venomIcon } from './art-data.mjs';

const assets = 'src/main/resources/assets/crittertrail';
const modernAssets = 'src/compat/1.21.4/resources/assets/crittertrail';
const itemDefinitions = `${modernAssets}/items`;
const java = 'src/main/java/io/github/crittertrail/client';
const output = (path, contents) => {
  mkdirSync(dirname(path), { recursive: true });
  writeFileSync(path, contents);
};
const json = (path, object) => output(path, JSON.stringify(object, null, 2) + '\n');

function png(path, w, h, rgba) {
  const chunk = (type, data) => {
    const body = Buffer.concat([Buffer.from(type), data]);
    let crc = -1;
    for (const byte of body) {
      crc ^= byte;
      for (let i = 0; i < 8; i++) crc = (crc >>> 1) ^ (crc & 1 ? 0xedb88320 : 0);
    }
    const size = Buffer.alloc(4), sum = Buffer.alloc(4);
    size.writeUInt32BE(data.length); sum.writeUInt32BE((~crc) >>> 0);
    return Buffer.concat([size, body, sum]);
  };
  const header = Buffer.alloc(13);
  header.writeUInt32BE(w); header.writeUInt32BE(h, 4); header[8] = 8; header[9] = 6;
  const rows = Buffer.alloc(h * (w * 4 + 1));
  for (let y = 0; y < h; y++) Buffer.from(rgba.subarray(y * w * 4, (y + 1) * w * 4)).copy(rows, y * (w * 4 + 1) + 1);
  output(path, Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]), chunk('IHDR', header),
    chunk('IDAT', deflateSync(rows)), chunk('IEND', Buffer.alloc(0))]));
}
const rgb = hex => [0, 2, 4].map(i => parseInt(hex.slice(i, i + 2), 16));
const textureSize = 128;
const float = value => `${value}F`;
const vector = values => values.map(float).join(', ');
function generateMesh(species, parts) {
  const pixels = new Uint8Array(textureSize * textureSize * 4);
  const fill = (u,v,w,h,material,side,detail) => {
    for (let y=0;y<h;y++) for (let x=0;x<w;x++) {
      const color = paintModelPixel(u,v,w,h,material,side,detail,x,y);
      pixels.set([...color,255], ((v+y)*textureSize+u+x)*4);
    }
  };
  let u=0,v=0,row=0;
  const lines = [];
  for (const limb of parts) {
    const name = limb.name;
    lines.push(`        var ${name} = CubeListBuilder.create();`);
    for (const b of limb.boxes) {
      const {w,h,d,mat,detail}=b;
      const tw=2*w+2*d, th=d+h;
      if (u+tw>textureSize) { v+=row; u=0; row=0; }
      if (v+th>textureSize) throw new Error(`Texture overflow for ${species}`);
      fill(u+d,v,w,d,mat,'top',detail);
      fill(u+d+w,v,w,d,mat,'bottom',detail);
      fill(u,v+d,d,h,mat,'left',detail);
      fill(u+d,v+d,w,h,mat,'front',detail);
      fill(u+d+w,v+d,d,h,mat,'right',detail);
      fill(u+2*d+w,v+d,w,h,mat,'back',detail);
      b.uv=[u,v];
      lines.push(`        ${name}.texOffs(${u}, ${v}).addBox(${vector([b.x,b.y,b.z])}, ${w}, ${h}, ${d});`);
      u+=tw+1; row=Math.max(row,th+1);
    }
    const pose = limb.rotation.some(Boolean) ? `PartPose.offsetAndRotation(${vector([...limb.pivot,...limb.rotation])})`
      : `PartPose.offset(${vector(limb.pivot)})`;
    const used = parts.some(p=>p.parent===name);
    lines.push(`        ${used?`var ${name}Part = `:''}${limb.parent}Part.addOrReplaceChild("${name}", ${name}, ${pose});`);
  }
  png(`${assets}/textures/entity/${species}.png`,textureSize,textureSize,pixels);
  return `    static LayerDefinition ${species}() {\n        var mesh = new MeshDefinition();\n        var rootPart = mesh.getRoot();\n${lines.join('\n')}\n        return LayerDefinition.create(mesh, ${textureSize}, ${textureSize});\n    }\n`;
}
output(`${java}/PetMeshes.java`, `package io.github.crittertrail.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

/** Generated from tools/art-data.mjs. Model geometry is covered by LICENSE-ASSETS. */
final class PetMeshes {
    private PetMeshes() {}

${Object.entries(models).map(([id, parts]) => generateMesh(id, parts)).join('\n')}}
`);

function icon(rows, scale=1, size=16) {
  const image = new Uint8Array(size*size*4);
  const x0=Math.floor((size-Math.max(...rows.map(row=>row.length))*scale)/2);
  const y0=Math.floor((size-rows.length*scale)/2);
  for (const [y,row] of rows.entries()) for (const [x,c] of [...row].entries()) if (iconColors[c]) {
    for(let dy=0;dy<scale;dy++) for(let dx=0;dx<scale;dx++)
      image.set([...rgb(iconColors[c]),255], ((y0+y*scale+dy)*size+(x0+x*scale+dx))*4);
  }
  return image;
}
for (const [id, rows] of Object.entries(icons)) {
  png(`${assets}/textures/item/${id}.png`,16,16,icon(rows));
  json(`${assets}/models/item/${id}.json`,{ parent:'minecraft:item/generated', textures:{layer0:`crittertrail:item/${id}`} });
  json(`${itemDefinitions}/${id}.json`, { model: { type: 'minecraft:model', model: `crittertrail:item/${id}` } });
}
png(`${assets}/textures/mob_effect/neurovenom.png`,18,18,icon(venomIcon,1,18));
// The 1.21.4 item definitions own tinting; reuse the gameplay registry's egg palette.
const speciesSource = readFileSync('src/main/java/io/github/crittertrail/PetSpecies.java', 'utf8');
const eggColors = new Map(Array.from(
  speciesSource.matchAll(/\b[A-Z_]+\("(\w+)",[^\r\n]*?(0x[0-9a-f]{6}),\s*(0x[0-9a-f]{6}),/gi),
  ([, id, base, spots]) => [id, [Number(base), Number(spots)]],
));
// The original mod sprite uses two tinted masks so it does not depend on a vanilla egg template.
const eggPattern = [
  '....####....',
  '...######...',
  '..####oo##..',
  '..####oo##..',
  '.##########.',
  '.#oo#######.',
  '##oo########',
  '########oo##',
  '####o###oo##',
  '####oo######',
  '.##########.',
  '..########..',
  '....####....',
];
function eggMask(spots) {
  const pixels = new Uint8Array(16 * 16 * 4);
  for (const [y, row] of eggPattern.entries()) {
    for (const [x, mark] of [...row].entries()) {
      if (spots ? mark !== 'o' : mark === '.') continue;
      const shade = spots || (x > 1 && x < 10 && y !== 12) ? 255 : 184;
      pixels.set([shade, shade, shade, 255], ((y + 1) * 16 + x + 2) * 4);
    }
  }
  return pixels;
}
png(`${modernAssets}/textures/item/pet_egg_base.png`, 16, 16, eggMask(false));
png(`${modernAssets}/textures/item/pet_egg_spots.png`, 16, 16, eggMask(true));
json(`${modernAssets}/models/item/pet_egg.json`, {
  parent: 'minecraft:item/generated',
  textures: { layer0: 'crittertrail:item/pet_egg_base', layer1: 'crittertrail:item/pet_egg_spots' },
});
for (const id of Object.keys(models)) {
  const colors = eggColors.get(id);
  if (!colors) throw new Error(`Missing spawn egg colors for ${id}`);
  json(`${assets}/models/item/${id}_spawn_egg.json`,{parent:'minecraft:item/template_spawn_egg'});
  json(`${itemDefinitions}/${id}_spawn_egg.json`, { model: {
    type: 'minecraft:model', model: 'crittertrail:item/pet_egg',
    tints: colors.map(value => ({ type: 'minecraft:constant', value: value | 0xff000000 })),
  } });
}
png('src/main/resources/crittertrail.png',128,128,icon(logo,8,128));
