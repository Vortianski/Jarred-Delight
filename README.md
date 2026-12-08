# Jarred Delight

An addon for Farmer's Delight focused on food preservation.
Discover natural salt deposits, prepare brine, pickle vegetables
and fish, and create new foods through traditional preservation
methods.

## Version Support

### SUPPORTED
| Loader   | Version | Contributor |
|----------|---------|-------------|
| NeoForge | 1.21.1  | None        |
| Fabric   | 1.21.1  | None        |

### PLANNED
| Loader | Version |
|--------|---------|
| Forge  | 1.20.1  |
| Fabric | 1.20.1  |

### NOT PLANNED
| Loader | Version | Explanation |
|--------|---------|-------------|
| All    | <1.20.1 | Older versions are not currently planned |

## Supported Languages

| Language  | Translator |
|-----------|------------|
| English   | Vortianski |
| Russian   | Vortianski |
| Ukrainian | Vortianski |

## Features

<details>
<summary><strong>Jar</strong></summary>

The **Jar** is the main block used for food preservation.
It can store up to five items and 1000 mB of liquid.

Jars can be sealed and unsealed by sneak-right-clicking
with an empty hand. Once sealed, the ingredients inside
begin processing if they match a valid recipe.

Sealed jars retain their contents when broken, allowing
you to transport both items and liquids.

</details>

<details>
<summary><strong>Salt</strong></summary>

Salt deposits naturally generate underground in the Overworld.

Salt blocks can be broken by hand, but using a pickaxe
speeds up the process. Each block drops between two and
four salt, with Fortune increasing the chances of receiving
the maximum amount.

Salt is used in various preservation recipes and can also
be stored in salt bags.

</details>

<details>
<summary><strong>Brine</strong></summary>

Brine is a liquid made from water and salt, primarily used
for pickling vegetables and fish.

Different preservation recipes require and consume
different amounts of brine.

Brine can also be stored in glass bottles and consumed
to remove the Poison effect.

</details>

<details>
<summary><strong>Pickling</strong></summary>

Pickling allows you to turn ordinary ingredients into
preserved foods using brine and a sealed jar.

Pickled foods generally provide better saturation than
their unprocessed counterparts.

### Pickled Foods

| Food                  | Main ingredient |
|-----------------------|-----------------|
| Pickled Beetroot      | Beetroot        |
| Pickled Cabbage       | Cabbage         |
| Pickled Carrot        | Carrot          |
| Pickled Onion         | Onion           |
| Pickled Tomato        | Tomato          |
| Pickled Melon Slice   | Melon Slice     |
| Pickled Cod           | Cod Slice       |
| Pickled Salmon        | Salmon Slice    |

Vegetables can be pickled individually or in batches,
while fish requires additional ingredients.

</details>

<details>
<summary><strong>Salting</strong></summary>

Not all preservation recipes require liquids.

Salt can be used directly alongside other ingredients
to create preserved foods.

Currently, this method allows you to prepare **Salo**
from raw porkchops and salt. Salo is a nutritious food
with high saturation.

</details>

<details>
<summary><strong>Condensed Milk</strong></summary>

Condensed milk can be prepared by processing milk and
sugar inside a sealed jar.

The resulting liquid can be extracted using glass bottles
and consumed.

</details>

## Mod Compatibility

| Mod              | Integration |
|------------------|-------------|
| Farmer's Delight | Required dependency and culinary ingredients |
| EMI              | Preservation recipes and fluid interactions |
| Jade             | Displays jar contents and processing progress |

EMI and Jade are optional but recommended for a more
convenient gameplay experience.

## Dependencies

Jarred Delight requires Farmer's Delight to function.

| Loader   | Required Mod |
|----------|--------------|
| NeoForge | [Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight) |
| Fabric   | [Farmer's Delight Refabricated](https://www.curseforge.com/minecraft/mc-mods/farmers-delight-refabricated) |

## Q&A

**Q: I want to help translate the mod into another language.**  
**A:** Feel free to contact me through any of my social
links, and we can discuss it.

**Q: Can I port your mod to another loader or Minecraft version?**  
**A:** Yes, as long as you credit me as the original creator.
You are also welcome to fork this repository or suggest
a merge/pull request.

**Q: Does the mod require Farmer's Delight?**  
**A:** Yes. Jarred Delight is designed as an addon for
Farmer's Delight and uses its ingredients in various recipes.

**Q: Can I add my own preservation recipes?**  
**A:** Yes. Jar recipes are data-driven and can be added
or modified through datapacks.