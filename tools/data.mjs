import { writeFileSync, mkdirSync } from 'node:fs';
import { dirname } from 'node:path';

const root = 'src/main/resources/data/crittertrail';
const legacyRecipes = 'src/compat/1.21.1/resources/data/crittertrail';
const modernRecipes = 'src/compat/1.21.2/resources/data/crittertrail';
const id = path => `crittertrail:${path}`;
const vanilla = path => `minecraft:${path}`;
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
};
for (const [name, entry] of Object.entries(species)) {
  save(`tags/worldgen/biome/${name}_habitat`,{replace:false, values:entry.biomes.map(vanilla)});
  const [minCount, maxCount] = entry.count;
  save(`neoforge/biome_modifier/${name}_spawn`,{type:'neoforge:add_spawns', biomes:`#${id(name+'_habitat')}`,
    spawners:{type:id(name),weight:entry.weight,minCount,maxCount}});
  save(`loot_table/entities/${name}`, {type:'minecraft:entity',pools:[]});
  for (const [name, count, ...ingredients] of entry.recipes) {
    const recipe = { type:'minecraft:crafting_shapeless', category:'misc',
      result:{id:id(name),count} };
    save(`recipe/${name}`, {...recipe, ingredients:ingredients.map(item=>({item:vanilla(item)}))},
      legacyRecipes);
    save(`recipe/${name}`, {...recipe, ingredients:ingredients.map(vanilla)},
      modernRecipes);
    // The first distinctive ingredient reveals this recipe in the recipe book.
    const triggerItem = ingredients.find(item=>item!=='bowl');
    save(`advancement/recipes/misc/${name}`, { parent:'minecraft:recipes/root',
      criteria:{ has_ingredient:{trigger:'minecraft:inventory_changed',conditions:{items:[{items:vanilla(triggerItem)}]}},
        has_recipe:{trigger:'minecraft:recipe_unlocked',conditions:{recipe:id(name)}} },
      requirements:[['has_ingredient','has_recipe']], rewards:{recipes:[id(name)]} });
  }
}
