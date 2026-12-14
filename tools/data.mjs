import { writeFileSync, mkdirSync } from 'node:fs';
import { dirname } from 'node:path';

const root = 'src/main/resources/data/crittertrail';
const legacyRecipes = 'src/compat/1.21.1/resources/data/crittertrail';
const modernRecipes = 'src/compat/1.21.2/resources/data/crittertrail';
const id = path => `crittertrail:${path}`;
const vanilla = path => `minecraft:${path}`;
const lootItem = (name, max, weight = 1) => ({ type:'minecraft:item', name:id(name), weight,
  functions:[{function:'minecraft:set_count',count:{type:'minecraft:uniform',min:1,max}}] });
const drops = {
  crab: [lootItem('raw_crab', 1, 3), lootItem('crab_shell', 2, 2)],
  hamster: [lootItem('foraged_seeds', 2)],
  snake: [lootItem('sandband_scale', 2)],
};
function save(path, object, outputRoot = root) {
  const file = `${outputRoot}/${path}.json`;
  mkdirSync(dirname(file), {recursive:true});
  writeFileSync(file, JSON.stringify(object,null,2)+'\n');
}
const species = {
  crab: { biomes:['beach','snowy_beach','stony_shore'], weight:8, count:[2,3],
    recipes:[['kelp_bite',4,'dried_kelp','wheat_seeds'],['shellfish_platter',1,'bowl','kelp','cod'],['tide_ball',1,'slime_ball','prismarine_shard','string']] },
  deer: { biomes:['forest','birch_forest','old_growth_birch_forest','meadow','flower_forest'], weight:6, count:[2,3],
    recipes:[['apple_slice',4,'apple'],['orchard_mash',1,'bowl','apple','sweet_berries','wheat'],['willow_ring',1,'stick','stick','string','vine']] },
  hamster: { biomes:['plains','sunflower_plains','meadow'], weight:9, count:[2,4],
    recipes:[['seed_cluster',4,'wheat_seeds','pumpkin_seeds'],['grain_porridge',1,'bowl','wheat','beetroot','wheat_seeds'],['chew_block',1,'stick','wheat_seeds','oak_planks']] },
  chameleon: { biomes:['jungle','sparse_jungle','bamboo_jungle','mangrove_swamp'], weight:7, count:[1,3],
    recipes:[['berry_lure',4,'sweet_berries','melon_seeds','sugar'],['honeyfruit_bowl',1,'bowl','honeycomb','melon_slice'],['vine_knot',1,'vine','bamboo','string']] },
  snake: { biomes:['savanna','savanna_plateau','badlands','wooded_badlands','desert','sparse_jungle'], weight:7, count:[1,2],
    recipes:[['egg_morsel',4,'egg','wheat_seeds'],['hunter_platter',1,'bowl','rabbit','egg'],['rattle_rope',1,'copper_ingot','string','bamboo']] },
  red_panda: { biomes:['bamboo_jungle','grove'], weight:5, count:[1,2],
    recipes:[['bamboo_berry_bite',4,'bamboo','sweet_berries'],['bamboo_fruit_bowl',1,'bowl','bamboo','apple'],['bamboo_spinner',1,'bamboo','bamboo','string']] },
  dewback_shrew: { biomes:['swamp','mangrove_swamp'], weight:7, count:[1,3],
    recipes:[['dew_sugar_seed',4,'beetroot_seeds','sugar'],['berry_grain_bowl',1,'bowl','wheat','sweet_berries'],['moss_puff',1,'moss_block','string']] },
  kilncrest_jerboa: { biomes:['badlands','wooded_badlands'], weight:7, count:[1,2],
    recipes:[['toasted_seeds',4,'pumpkin_seeds','wheat'],['melon_root_platter',1,'bowl','melon_slice','beetroot'],['clay_rattle',1,'brick','stick','string']],
    loot:[{rolls:1, conditions:[{condition:vanilla('killed_by_player')},{condition:vanilla('random_chance'),chance:0.25}],
      entries:[{type:vanilla('item'),name:id('kiln_crest_chip')}]}] },
  frostclaw_badger: { biomes:['snowy_plains','snowy_taiga','snowy_slopes'], weight:6, count:[1,2],
    recipes:[['snowberry_crunch',4,'sweet_berries','beetroot_seeds'],['winter_fruit_platter',1,'bowl','apple','carrot','sweet_berries'],['spruce_roller',1,'spruce_planks','spruce_planks','string']] },
};
for (const [name, entry] of Object.entries(species)) {
  save(`tags/worldgen/biome/${name}_habitat`,{replace:false, values:entry.biomes.map(vanilla)});
  const [minCount, maxCount] = entry.count;
  save(`neoforge/biome_modifier/${name}_spawn`,{type:'neoforge:add_spawns', biomes:`#${id(name+'_habitat')}`,
    spawners:{type:id(name),weight:entry.weight,minCount,maxCount}});
  save(`loot_table/entities/${name}`, {type:'minecraft:entity',
    pools:entry.loot ?? (drops[name] ? [{rolls:1,entries:drops[name]}] : [])});
  for (const [name, count, ...ingredients] of entry.recipes) {
    const triggerItem = ingredients.find(item=>item!=='bowl');
    shapeless(name, name, count, ingredients.map(vanilla), vanilla(triggerItem));
  }
}

for (const tag of ['powder_snow_walkable_mobs','freeze_immune_entity_types']) {
  save(`tags/entity_type/${tag}`, {replace:false,values:[id('frostclaw_badger')]}, 'src/main/resources/data/minecraft');
}

function shapeless(name, result, count, ingredients, triggerItem) {
  const recipe = {type:'minecraft:crafting_shapeless', category:'misc', result:{id:id(result),count}};
  save(`recipe/${name}`, {...recipe, ingredients:ingredients.map(item=>({item}))}, legacyRecipes);
  save(`recipe/${name}`, {...recipe, ingredients}, modernRecipes);
  unlock(name, triggerItem);
}

shapeless('seed_cluster_from_foraged_seeds', 'seed_cluster', 2, [id('foraged_seeds')], id('foraged_seeds'));
shapeless('rattle_rope_from_sandband_scale', 'rattle_rope', 1,
  [id('sandband_scale'), vanilla('string'), vanilla('bamboo')], id('sandband_scale'));
shapeless('clay_rattle_from_kiln_crest_chip', 'clay_rattle', 1,
  [id('kiln_crest_chip'), vanilla('stick'), vanilla('string')], id('kiln_crest_chip'));

function unlock(name, triggerItem, category = 'misc') {
  save(`advancement/recipes/${category}/${name}`, { parent:'minecraft:recipes/root',
    criteria:{ has_ingredient:{trigger:'minecraft:inventory_changed',conditions:{items:[{items:triggerItem}]}},
      has_recipe:{trigger:'minecraft:recipe_unlocked',conditions:{recipe:id(name)}} },
    requirements:[['has_ingredient','has_recipe']], rewards:{recipes:[id(name)]} });
}

for (const meat of ['crab']) {
  const ingredient = id(`raw_${meat}`);
  for (const [method, time] of [['smelting',200], ['smoking',100], ['campfire_cooking',600]]) {
    const result = `cooked_${meat}`;
    const name = method === 'smelting' ? result : `${result}_from_${method}`;
    const recipe = { type:vanilla(method), category:'food', cookingtime:time, experience:0.35, result:{id:id(result)} };
    save(`recipe/${name}`, {...recipe, ingredient:{item:ingredient}}, legacyRecipes);
    save(`recipe/${name}`, {...recipe, ingredient}, modernRecipes);
    unlock(name, ingredient, 'food');
  }
}

const shell = id('crab_shell');
save('tags/item/repairs_crab_armor', {replace:false,values:[shell]});
for (const [piece, pattern] of Object.entries({
  helmet:['###','# #'], chestplate:['# #','###','###'], leggings:['###','# #','# #'], boots:['# #','# #'],
})) {
  const name = `crab_${piece}`;
  const recipe = { type:'minecraft:crafting_shaped', category:'equipment', pattern, result:{id:id(name)} };
  save(`recipe/${name}`, {...recipe, key:{'#':{item:shell}}}, legacyRecipes);
  save(`recipe/${name}`, {...recipe, key:{'#':shell}}, modernRecipes);
  unlock(name, shell, 'combat');
}
