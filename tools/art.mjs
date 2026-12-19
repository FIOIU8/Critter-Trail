// SPDX-License-Identifier: Apache-2.0
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { dirname } from 'node:path';
import { deflateSync } from 'node:zlib';
import { iconColors, icons, logo, models, paintModelPixel, venomIcon } from './art-data.mjs';
import { spawnEggs } from './spawn-egg-art.mjs';

const assets = 'src/main/resources/assets/crittertrail';
const itemModelAssets = 'src/compat/1.21.4/resources/assets/crittertrail';
const itemDefinitions = `${itemModelAssets}/items`;
const legacyEggAssets = 'src/compat/legacy-spawn-eggs/resources/assets/crittertrail';
const tintedEggAssets = 'src/compat/1.21.4/egg-resources/assets/crittertrail';
const paintedEggAssets = 'src/compat/1.21.5/resources/assets/crittertrail';
const java = 'src/main/java/io/github/crittertrail/client';
const output = (path, contents) => {
  mkdirSync(dirname(path), { recursive: true });
  writeFileSync(path, contents);
};
const json = (path, object) => output(path, JSON.stringify(object, null, 2) + '\n');

// Model validation: same-facing coplanar faces overlap in depth and z-fight in game.
// Check every species at its rest pose before writing any generated file.
const identityMatrix = [1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1];
const multiply = (a, b) => {
  const result = new Array(16).fill(0);
  for (let column = 0; column < 4; column++) for (let row = 0; row < 4; row++)
    for (let k = 0; k < 4; k++) result[column * 4 + row] += a[k * 4 + row] * b[column * 4 + k];
  return result;
};
const translation = (x, y, z) => [1,0,0,0, 0,1,0,0, 0,0,1,0, x,y,z,1];
const rotationX = angle => {
  const c = Math.cos(angle), s = Math.sin(angle);
  return [1,0,0,0, 0,c,s,0, 0,-s,c,0, 0,0,0,1];
};
const rotationY = angle => {
  const c = Math.cos(angle), s = Math.sin(angle);
  return [c,0,-s,0, 0,1,0,0, s,0,c,0, 0,0,0,1];
};
const rotationZ = angle => {
  const c = Math.cos(angle), s = Math.sin(angle);
  return [c,s,0,0, -s,c,0,0, 0,0,1,0, 0,0,0,1];
};
const transformPoint = (m, x, y, z) => [
  m[0]*x + m[4]*y + m[8]*z + m[12],
  m[1]*x + m[5]*y + m[9]*z + m[13],
  m[2]*x + m[6]*y + m[10]*z + m[14],
];
const dot = (a, b) => a[0]*b[0] + a[1]*b[1] + a[2]*b[2];
const subtract = (a, b) => [a[0]-b[0], a[1]-b[1], a[2]-b[2]];
const cross = (a, b) => [a[1]*b[2] - a[2]*b[1], a[2]*b[0] - a[0]*b[2], a[0]*b[1] - a[1]*b[0]];
const normalize = v => { const length = Math.hypot(...v); return [v[0]/length, v[1]/length, v[2]/length]; };
const CUBE_FACES = [
  ['-x', [0,4,6,2]], ['+x', [1,3,7,5]], ['-y', [0,1,5,4]],
  ['+y', [2,6,7,3]], ['-z', [0,2,3,1]], ['+z', [4,5,7,6]],
];
function modelFaces(parts) {
  const faces = [];
  const visit = (part, parentMatrix) => {
    const [px, py, pz] = part.pivot;
    const [rx, ry, rz] = part.rotation;
    // Matches ModelPart.translateAndRotate: pivot, Z rotation, Y rotation, X rotation.
    let matrix = multiply(parentMatrix, translation(px, py, pz));
    matrix = multiply(multiply(multiply(matrix, rotationZ(rz)), rotationY(ry)), rotationX(rx));
    for (const box of part.boxes) {
      const corner = (x, y, z) => transformPoint(matrix, x ? box.x + box.w : box.x,
        y ? box.y + box.h : box.y, z ? box.z + box.d : box.z);
      const corners = [corner(0,0,0), corner(1,0,0), corner(0,1,0), corner(1,1,0),
        corner(0,0,1), corner(1,0,1), corner(0,1,1), corner(1,1,1)];
      for (const [name, indices] of CUBE_FACES) {
        const points = indices.map(i => corners[i]);
        const normal = normalize(cross(subtract(points[1], points[0]), subtract(points[2], points[0])));
        faces.push({ part: part.name, box, name, points, normal, distance: dot(normal, points[0]) });
      }
    }
    for (const child of parts) if (child.parent === part.name) visit(child, matrix);
  };
  for (const root of parts) if (root.parent === 'root') visit(root, identityMatrix);
  return faces;
}
const signedArea = polygon => polygon.reduce((sum, point, i) => {
  const next = polygon[(i + 1) % polygon.length];
  return sum + point[0] * next[1] - next[0] * point[1];
}, 0) / 2;
function clipPolygon(subject, clip) {
  let result = signedArea(subject) < 0 ? [...subject].reverse() : subject;
  const clipPoly = signedArea(clip) < 0 ? [...clip].reverse() : clip;
  for (let i = 0; i < clipPoly.length && result.length; i++) {
    const a = clipPoly[i], b = clipPoly[(i + 1) % clipPoly.length];
    const edge = q => (b[0] - a[0]) * (q[1] - a[1]) - (b[1] - a[1]) * (q[0] - a[0]);
    const intersection = (p, q) => {
      const dp = edge(p), dq = edge(q), t = dp / (dp - dq);
      return [p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t];
    };
    const input = result;
    result = [];
    for (let j = 0; j < input.length; j++) {
      const p = input[j], q = input[(j + 1) % input.length], pIn = edge(p) >= -1e-9, qIn = edge(q) >= -1e-9;
      if (qIn) { if (!pIn) result.push(intersection(p, q)); result.push(q); }
      else if (pIn) result.push(intersection(p, q));
    }
  }
  return result;
}
function coplanarOverlaps(species, parts) {
  const faces = modelFaces(parts);
  const issues = [];
  for (let i = 0; i < faces.length; i++) for (let j = i + 1; j < faces.length; j++) {
    const a = faces[i], b = faces[j];
    if (a.box === b.box || dot(a.normal, b.normal) < 1 - 1e-6) continue;
    if (b.points.some(point => Math.abs(dot(a.normal, point) - a.distance) > 1e-5)) continue;
    const u = normalize(subtract(a.points[1], a.points[0]));
    const v = cross(a.normal, u);
    const project = point => [dot(subtract(point, a.points[0]), u), dot(subtract(point, a.points[0]), v)];
    const overlap = Math.abs(signedArea(clipPolygon(a.points.map(project), b.points.map(project))));
    if (overlap <= 1e-5) continue;
    issues.push({ species, a, b, overlap });
  }
  return issues;
}
function validateModelGeometry() {
  const issues = Object.entries(models).flatMap(([species, parts]) => coplanarOverlaps(species, parts));
  if (!issues.length) return;
  const describe = face => `${face.part}[${[face.box.x, face.box.x + face.box.w].join('..')}, ${
    [face.box.y, face.box.y + face.box.h].join('..')}, ${[face.box.z, face.box.z + face.box.d].join('..')}] ${face.name}`;
  throw new Error('Coplanar same-facing model faces would z-fight:\n' + issues.map(issue =>
    `  ${issue.species}: ${describe(issue.a)} vs ${describe(issue.b)} (overlap ${issue.overlap.toFixed(3)})`).join('\n'));
}
validateModelGeometry();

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

function icon(rows, scale=1, size=16, colors=iconColors) {
  const image = new Uint8Array(size*size*4);
  const x0=Math.floor((size-Math.max(...rows.map(row=>row.length))*scale)/2);
  const y0=Math.floor((size-rows.length*scale)/2);
  for (const [y,row] of rows.entries()) for (const [x,c] of [...row].entries()) if (colors[c]) {
    for(let dy=0;dy<scale;dy++) for(let dx=0;dx<scale;dx++)
      image.set([...rgb(colors[c]),255], ((y0+y*scale+dy)*size+(x0+x*scale+dx))*4);
  }
  return image;
}
for (const [id, rows] of Object.entries(icons)) {
  png(`${assets}/textures/item/${id}.png`,16,16,icon(rows));
  json(`${assets}/models/item/${id}.json`,{ parent:'minecraft:item/generated', textures:{layer0:`crittertrail:item/${id}`} });
  json(`${itemDefinitions}/${id}.json`, { model: { type: 'minecraft:model', model: `crittertrail:item/${id}` } });
}

// Paint the outer and inner vanilla humanoid armor UVs without borrowing vanilla textures.
function shellArmor(inner) {
  const pixels = new Uint8Array(64 * 32 * 4);
  const palette = ['59313a', '923b39', 'c44d40', 'e66f4c', 'ffc47e'];
  const box = (u, v, w, h, d, paint) => {
    const faces = [
      ['right',u,v+d,d,h], ['front',u+d,v+d,w,h], ['left',u+d+w,v+d,d,h],
      ['back',u+2*d+w,v+d,w,h], ['top',u+d,v,w,d], ['bottom',u+d+w,v,w,d],
    ];
    for (const [face, x0, y0, width, height] of faces) {
      for (let y = 0; y < height; y++) for (let x = 0; x < width; x++) {
        const shade = paint(face, x, y, width, height);
        if (shade != null) pixels.set([...rgb(palette[shade]), 255], ((y0+y)*64+x0+x)*4);
      }
    }
  };
  const plate = (face, x, y, w, h, rings) => {
    if (face === 'bottom') return 1;
    if (y === 0 || rings.includes(y)) return x === 0 || x === w-1 ? 1 : 4;
    if (y === h-1) return 0;
    if (x === 0 || x === w-1) return 1;
    return face !== 'back' && (x+y)%4 === 0 ? 3 : 2;
  };
  if (inner) {
    box(16,16,8,12,4,(f,x,y,w,h) => f === 'bottom' || y < 8 ? null : plate(f,x,y,w,h,[8]));
    box(0,16,4,12,4,(f,x,y,w,h) => f === 'bottom' || (f !== 'top' && y > 8) ? null : plate(f,x,y,w,h,[4,7]));
  } else {
    box(0,0,8,8,8,(f,x,y,w,h) => {
      if (f === 'bottom' || (f === 'front' && y >= 4 && x >= 2 && x <= 5)) return null;
      if (f === 'front' && y === 3 && (x === 1 || x === 6)) return 4;
      return plate(f,x,y,w,h,[2]);
    });
    box(16,16,8,12,4,(f,x,y,w,h) => plate(f,x,y,w,h,[3,6,9]));
    box(40,16,4,12,4,(f,x,y,w,h) => f !== 'top' && (f === 'bottom' || y > 6) ? null : plate(f,x,y,w,h,[1,5]));
    box(0,16,4,12,4,(f,x,y,w,h) => f === 'top' || (f !== 'bottom' && y < 7) ? null : plate(f,x,y,w,h,[7,10]));
  }
  return pixels;
}
const legacyArmorAssets = 'src/compat/1.21.1/resources/assets/crittertrail';
const firstEquipmentAssets = 'src/compat/1.21.2/resources/assets/crittertrail';
for (const [layer, type] of ['humanoid', 'humanoid_leggings'].entries()) {
  const pixels = shellArmor(layer === 1);
  png(`${legacyArmorAssets}/textures/models/armor/crab_shell_layer_${layer+1}.png`,64,32,pixels);
  png(`${firstEquipmentAssets}/textures/entity/equipment/${type}/crab_shell.png`,64,32,pixels);
}
const shellLayers = { layers: {
  humanoid: [{ texture: 'crittertrail:crab_shell' }],
  humanoid_leggings: [{ texture: 'crittertrail:crab_shell' }],
} };
json(`${firstEquipmentAssets}/models/equipment/crab_shell.json`,shellLayers);
json(`${itemModelAssets}/equipment/crab_shell.json`,shellLayers);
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
png(`${tintedEggAssets}/textures/item/pet_egg_base.png`, 16, 16, eggMask(false));
png(`${tintedEggAssets}/textures/item/pet_egg_spots.png`, 16, 16, eggMask(true));
json(`${tintedEggAssets}/models/item/pet_egg.json`, {
  parent: 'minecraft:item/generated',
  textures: { layer0: 'crittertrail:item/pet_egg_base', layer1: 'crittertrail:item/pet_egg_spots' },
});
if (Object.keys(spawnEggs).length !== eggColors.size || [...eggColors.keys()].some(id => !spawnEggs[id])) {
  throw new Error('Painted spawn egg IDs must match PetSpecies');
}
for (const [id, colors] of eggColors) {
  const { rows, palette } = spawnEggs[id];
  if (rows.length !== 16 || rows.some(row => row.length !== 16
      || [...row].some(pixel => pixel !== '.' && !Object.hasOwn(palette, pixel)))) {
    throw new Error(`Invalid 16x16 spawn egg artwork for ${id}`);
  }
  const item = `${id}_spawn_egg`;
  const resource = `crittertrail:item/${item}`;
  json(`${legacyEggAssets}/models/item/${item}.json`, { parent: 'minecraft:item/template_spawn_egg' });
  json(`${tintedEggAssets}/items/${item}.json`, { model: {
    type: 'minecraft:model', model: 'crittertrail:item/pet_egg',
    tints: colors.map(value => ({ type: 'minecraft:constant', value: value | 0xff000000 })),
  } });
  png(`${paintedEggAssets}/textures/item/${item}.png`, 16, 16, icon(rows, 1, 16, palette));
  json(`${paintedEggAssets}/models/item/${item}.json`, { parent: 'minecraft:item/generated', textures: { layer0: resource } });
  json(`${paintedEggAssets}/items/${item}.json`, { model: { type: 'minecraft:model', model: resource } });
}
png('src/main/resources/crittertrail.png',128,128,icon(logo,8,128));
