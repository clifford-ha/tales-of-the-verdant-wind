package cliffordha.totvw.client;

import oshi.util.tuples.Pair;

import java.util.List;

import static cliffordha.totvw.util.TextFormat.*;

public class Changelogs {
    public static List<Pair<String, String>> getChangelogs() {
        return List.of(
                new Pair<>("Author's Note", authors_note()),
                new Pair<>("Version 1.2.7", ver_1_2_7()),
                new Pair<>("Version 1.2.5", ver_1_2_5()),
                new Pair<>("Version 1.2.2", ver_1_2_2()),
                new Pair<>("Version 1.2.1", ver_1_2_1()),
                new Pair<>("Version 1.2.0", ver_1_2_0()),
                new Pair<>("Version 1.2.0-beta", ver_1_2_0_beta()),
                new Pair<>("Version 1.1.15", ver_1_1_15()),
                new Pair<>("Version 1.1.10", ver_1_1_10()),
                new Pair<>("Version 1.1.10-beta", ver_1_1_10_beta()),
                new Pair<>("Version 1.1.0", ver_1_1_0()),
                new Pair<>("Version 1.0.37", ver_1_0_37()),
                new Pair<>("Version 1.0.35", ver_1_0_35()),
                new Pair<>("Version 1.0.3", ver_1_0_3()),
                new Pair<>("Version 1.0.21-DEV 01", ver_1_0_21_dev()),
                new Pair<>("Version 1.0.20", ver_1_0_20()),
                new Pair<>("Version 1.0.2", ver_1_0_2()),
                new Pair<>("Version 1.0.1.200", ver_1_0_1_200()),
                new Pair<>("Version 1.0.1.100", ver_1_0_1_100()),
                new Pair<>("Version 1.0.1", ver_1_0_1()),
                new Pair<>("Version 1.0.1 Beta", ver_1_0_1_beta())

        );
    }
    public static String authors_note() {
        return bold("FUTURE PLANS") + nextLine
                + "I'm working on improving the mod's performance and stability first before adding bigger features and extensions (vanilla) of the enchantments." + nextParagraph
                + "I also encourage you to report any bugs or issues that you find cuz it can help a lot :) You can do this by going to my Modrinth page and clicking the [Report Issues] on the right-side panel." + nextParagraph

                + "Do share it with others too if you find it enjoyable!";
    }
    public static String ver_1_2_7() {
        return
                bold("LATEST ADDITIONS") + nextLine
                        + "• Added a Changelog screen that is accessible from the mod's dedicated config screen." + nextLine
                        + "• [STC] Added a Verdant Record that tracks certain statistics of both the player and wolf. Hold shift while inside the main status screen." + nextLine
                        + "• Added a fade-out effect after using the Genesis Runestone Plate." + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• Enchantment logic code restructure. Issues that arise while the wolf performs an enchantment's effects won't stop the other effects from applying and an error log will be generated." + nextLine
                        + "• Updated the mod's dedicated config screen for better alignment and introduced version names (if present)." + nextLine
                        + "• The Lodestone Wind Core has been converted into a BlockEntity. This change was due to the fact that it has more transmutation than the entire vanilla blocks combined :)" + nextLine
                        + "• Ocean Monuments can now be found in the Verdant Biomes." + nextLine
                        + "• [STC] Removed the Genesis Runestone Plate in Ancient City chests as it conflicts with the lore of this mod." + nextLine
                        + "• Obtaining the Tether Runestone Plate now requires the Elder Guardian to be slain in Nolayan (the Fragmented World) whilst having your wolf companion nearby." + nextLine
                        + "• Limited the amount of Tether Runestone Plate that can be acquired to 2." + nextLine
                        + "• The Atrocity Mechanic won't record non-verdant-damageType villagers." + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Severe crash issue caused by killing a wolf with an armor when using the Wolf Damage Distribution option." + nextLine
                        + "• A crash that happens when a player's eye level is blurred while inside a Verixium Fluid." + nextLine
                        + "• The missing attribute modifier for the Verixium Wolf Armor." + nextLine
                        + "• The incorrect recipe for the Verixium Ingot." + nextLine
                        + "• allowDeath event always defaulting to false which affected the Tether Runestone effects."
                ;
    }
    public static String ver_1_2_5() {
        return
                bold("LATEST ADDITIONS") + nextParagraph

                        + bold("The Waking Fog: ")
                        + "Players within certain forest biomes may experience the unstable influence of the Fragmented World. Stay indoors and stay close to your companions."
                        + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• Verixium Fluids now turn to deepslate in the Nether after some time if there are no Ice blocks beside it. Also updated its behavior to match the intended effect." + nextLine
                        + "• Lodestone Wind Cores and Wind Veil or Blessing of the Verdant Wind effect will disperse the effects of the Waking Fog." + nextLine
                        + "• Recalibrated the Verdant Biomes' water shading to make it less harsh.";
    }
    public static String ver_1_2_2() {
        return
                bold("FIXES") + nextLine
                        + "• Might enchantment incorrectly applying Absorption effect to the target.";
    }
    public static String ver_1_2_1() {
        return
                "Mod update to 26.4"
                        + nextParagraph

                        + bold("ENCHANTMENT ADDITIONS") + nextLine
                        + bold("Arctic Winds: ")
                        + "Wolves with this enchantment and entities affected by the Arctic Affliction and Frost Bound statuses won't break the Brittle Ice when they step on it. Additionally, the enchantment will break the surrounding ice blocks when wolf is trapped and is about to suffocate."
                        + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• Config Screen: Added special messages that appear on certain dates and time."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Updated the mob effect stacking logic to prevent the duration from exceeding the set limit." + nextLine
                        + "• Fixed the Slowness effect applied by the Verixium fluid.";
    }
    public static String ver_1_2_0() {
        return
                "Late Halloween and early Christmas is here!"
                        + nextParagraph

                        + bold("LATEST ENCHANTMENT ADDITION") + nextLine
                        + bold("Arctic Winds: ")
                        + "An enchantment that can both apply Arctic inflictions and thermally burn enemies! See the Enchantments Handbook for the full description."
                        + nextParagraph

                        + bold("REWORKED ENCHANTMENTS") + nextLine
                        + "• Withering: At level 3 or higher, the Fragmented Wolf skill is unlocked, which summons a temporary soul projection of a wolf." + nextLine
                        + "• Ignition: Enemies affected by its inflictions now get a corresponding reaction with the environment, as well as from other infliction types." + nextLine
                        + "• Lifting: Levitation now gives a greater upward force in the End Dimension, and affected mobs have their attacks nullified for a short time." + nextLine
                        + "• \"Wolf ATK Effects\" have been renamed to \"Wolf Effects\"."
                        + nextParagraph

                        + bold("LATEST ADDITIONS") + nextLine
                        + "• Verixium Sediment: A de-charged and impure form of Verixium used to craft Verixium Chunks. Obtained by putting a Bucket of Verixium Fluid in the Blast Furnace." + nextLine
                        + "• Wolf Effect Indicator: Visual text when causing a reaction or when an enchantment skill is triggered." + nextLine
                        + "• Wolf & Player Stat Screen: Opens with a keybind (unbound by default). Look directly at your companion to see their status, otherwise yours is shown." + nextLine
                        + "• Runestone Screen: The Tether Runestone can now be accessed through your companion's Status Screen." + nextLine
                        + "• Benediction [VW] items: Gunpowder gives 3 explosion nullifiers. Magma Cream and Blaze Powder give fire resistance." + nextLine
                        + "• Wolf Behaviour Extension: A server-side config that adds and modifies some behaviours." + nextLine
                        + "• Two new Scattered Page entries."
                        + nextParagraph

                        + bold("IMPORTANT CHANGES") + nextLine
                        + "• Cloth Config is no longer a required dependency."
                        + nextParagraph

                        + bold("Benediction of the Verdant Mountains") + nextLine
                        + "• Supports dimensional teleportation to the grantor's dimension so long as it is in a loaded chunk." + nextLine
                        + "• Revival by Proxy is no longer limited by wolf distance. Also applies to your wolf companions."
                        + nextParagraph

                        + bold("Benediction Return Point") + nextLine
                        + "• When you are present, you can choose what happens when your companion triggers Benediction. If not, wolves are recorded and respawn when you load back in or after revival." + nextLine
                        + "• With a return point and a Benediction stack, you can choose between returning to the point or being recorded (in their status screen)."
                        + nextParagraph

                        + bold("Teleport After Save") + nextLine
                        + "• Invalid return points teleport the wolf or player to the default spawn of that dimension." + nextLine
                        + "• Wolf TP All now supports Wolf TP Method."
                        + nextParagraph

                        + bold("Tether Runestone") + nextLine
                        + "• Removed some unneeded entries in the entity list." + nextLine
                        + "• Wolves can now auto attack listed tethered entities and independently load chunks (wolf must be loaded first)."
                        + nextParagraph

                        + bold("Alliance (Trust System)") + nextLine
                        + "• Added a GUI in the player's stat screen, an option to block requests, and request cooldowns and conditions." + nextLine
                        + "• Trusted players are synced to all tamed wolves every 3 seconds." + nextLine
                        + "• Wolves ignore damage from trusted players who also trust you." + nextLine
                        + "• Mutually trusted players aren't affected by each other's attacks."
                        + nextParagraph

                        + bold("Lodestone Wind Core") + nextLine
                        + "• Entities with Pressure Difference points may suffer an upward force when hit by a Wind Charge, and may drag other affected entities nearby." + nextLine
                        + "• Added an entity limiter to its scanner."
                        + nextParagraph

                        + bold("Handbooks & Config Screen") + nextLine
                        + "• Updated GUIs and entries. Hold shift in the Effects Handbook to view effect icons." + nextLine
                        + "• The config screen can be opened from Mod Menu, with updated GUIs and a working scrollbar."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Link status incorrectly applied without the Tether Runestone after an entity dies." + nextLine
                        + "• Crash from an unchecked cast to living entities in the Link status, improving mod compatibility." + nextLine
                        + "• Tamed wolves attacking other tamed wolves that were indirectly attacked by their owner." + nextLine
                        + "• Wrong durations from stacking effects granted by enchantments and the Lodestone Wind Core.";
    }
    public static String ver_1_2_0_beta() {
        return
                "A beta of the upcoming 1.2.0 release. It restructures quite a bit of content, so a world backup may be required!"
                        + nextParagraph

                        + bold("LATEST ADDITIONS") + nextLine
                        + "• Arctic Winds enchantment." + nextLine
                        + "• Wolf & Player Stat Screen." + nextLine
                        + "• Tether Runestone screen through the Status Screen." + nextLine
                        + "• Three new [VW] items: Gunpowder, Magma Cream and Blaze Powder." + nextLine
                        + "• Wolf Behaviour Extension (server-side config)."
                        + nextParagraph

                        + bold("IMPORTANT CHANGES") + nextLine
                        + "• Cloth Config is no longer required for this version." + nextLine
                        + "• Benediction supports dimensional teleportation, and Revival by Proxy is no longer limited by distance." + nextLine
                        + "• Updates to Return Point, Teleport After Save, Tether Runestone, Trust System and Lodestone Wind Core." + nextLine
                        + "• Updated handbooks and a dedicated config screen."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Link status, tamed wolf aggression and effect stacking fixes.";
    }
    public static String ver_1_1_15() {
        return
                bold("LATEST ADDITIONS") + nextLine
                        + "• New Config Screen (Fabric): Press [ to open it. Can be changed in Key Binds under Gameplay."
                        + nextParagraph

                        + bold("IMPORTANT CHANGES") + nextLine
                        + "• Vanilla wolf armor can now be directly enchanted in the Enchanting Table instead of using books."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Fixed a typo in the Tastes Like Ink advancement description." + nextLine
                        + "• Fixed the missing icon for the Holder of Life advancement." + nextLine
                        + "• Removed unintended items in the Scattered Pages creative tab.";
    }
    public static String ver_1_1_10() {
        return
                bold("LATEST ADDITIONS") + nextLine
                        + "• Tether Entity Blacklist Screen: Crouch and use a Paper on a wolf with a Link status. Blacklisted entities are not recorded or affected by the Tether Runestone."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Fixed the reversed tree grower for Verdant Spruce Sapling." + nextLine
                        + "• Fixed the long Wind Veil duration when teleporting wolves with a Tether Runestone Plate." + nextLine
                        + "• Fixed the invalid dimension checks for the Genesis Runestone Plate."
                        + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• Updated some Items Handbook entries." + nextLine
                        + "• Removed the optional sound configs for final implementation." + nextLine
                        + "• Player preferences now sync with the config file." + nextLine
                        + "• New version naming scheme: <mod_version> <minecraft_version> <optional>";
    }
    public static String ver_1_1_10_beta() {
        return
                bold("NEOFORGE PORT") + nextLine
                        + "A beta version for NeoForge."
                        + nextParagraph

                        + "A slight discrepancy is to be expected since nearly half of the code has been rewritten.";
    }
    public static String ver_1_1_0() {
        return
                bold("RUNESTONE UPDATE!") + nextLine
                        + "• Genesis: Can transport the soul to ∎∎∎∎∎∎∎." + nextLine
                        + "• Tether: Your companion can damage multiple enemies at once. Experimental: crouch and use it to recall all tamed wolves, even from other dimensions." + nextLine
                        + "• Efflorescence: Nearby crops grow faster and bypass light requirements." + nextLine
                        + "• Havoc: Your companion enhances your combat capabilities whenever an enemy lands a hit."
                        + nextParagraph

                        + bold("LATEST ADDITIONS") + nextLine
                        + "• Nolayan Dimension (Experimental)." + nextLine
                        + "• Verdant Farmlands: Thriving farmlands with no owner." + nextLine
                        + "• Updated villager trades." + nextLine
                        + "• Trust System re-introduced: players who trust each other ignore accidental hits."
                        + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• Verdant Wind's Blessing now triggers on damage exceeding health, and checks every 3 seconds at low health." + nextLine
                        + "• Wolves and baby wolves now use a Family ID. Old data will not work." + nextLine
                        + "• Restructured advancements and updated handbooks." + nextLine
                        + "• Enchantment effects work whether Wolf Armor Damage Distribution is on or off."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Guarded and updated Soul Runestone Plate summoning." + nextLine
                        + "• Verdant Spruce sign crafting and Verixium Fluid text." + nextLine
                        + "• Notifiers in multiplayer not hosted on a server.";
    }
    public static String ver_1_0_37() {
        return
                bold("CRITICAL ISSUE FIX") + nextLine
                        + "• Crash when dying with a Soul Runestone Plate and wolf souls without a Benediction Stack." + nextLine
                        + "• Crash when falling out of the world with a Totem of Undying in hand and a Soul Runestone. You will still die, but wolf souls can revive you.";
    }
    public static String ver_1_0_35() {
        return
                bold("ITEM & BLOCK UPDATES") + nextLine
                        + "• Soul Runestone Plate: Allows Revival by Proxy. Each wolf past the threshold (3) increases its chance of fragmenting." + nextLine
                        + "• Features Handbook, available through /totvw." + nextLine
                        + "• Lodestone Wind Core: New block model."
                        + nextParagraph

                        + bold("MECHANICS") + nextLine
                        + "• TP Methods: Choose how you or your companion teleports on Revival by Proxy, or teleport all nearby tamed wolves to you." + nextLine
                        + "• Teleport After Revival now checks for suffocating blocks." + nextLine
                        + "• Revival by Proxy: A carried wolf soul can revive you if it has more than 1 Benediction Stack, the Benediction enchantment, and stack sharing is enabled."
                        + nextParagraph

                        + bold("PATCH NOTES") + nextLine
                        + "• Config syncing changed. Deleting the old config file is recommended." + nextLine
                        + "• Low Health Threshold, Share Benediction Stack, Always Trigger Blessing and Teleport After Revival settings now use the client's preference." + nextLine
                        + "• Fixed typos in lore items and added more to uncover :3";
    }
    public static String ver_1_0_3() {
        return
                bold("ITEM ADDITIONS") + nextLine
                        + "• Soul Runestone Plate: Store your companion's soul and summon it anytime, anywhere." + nextLine
                        + "• Soul Runestone Fragments, used to craft the plate." + nextLine
                        + "• Scattered Pages with lore, found in certain chests."
                        + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• New command: /totvw get_atrocity_count" + nextLine
                        + "• Paralyze and Amplified Might changes from 1.0.21 DEV 01 are retained."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Server-side code now matches the client config for notifiers and attachments." + nextLine
                        + "• Crash when a wolf's attacker dies before the notifier appears.";
    }
    public static String ver_1_0_21_dev() {
        return
                bold("DEV 01 (subject to change)") + nextLine
                        + "• Astral Body Container: Store wolves and summon them later." + nextLine
                        + "• Items Handbook: /totvw items_handbook" + nextLine
                        + "• Paralyze: Much shorter Entity Interaction Range and no swimming underwater." + nextLine
                        + "• Amplified Might: +2 Entity Interaction Range at amplifier level 2.";
    }
    public static String ver_1_0_20() {
        return
                bold("CRITICAL ISSUE FIX") + nextLine
                        + "• Crash when loading the mod on a server, caused by wrong environment screen calls.";
    }
    public static String ver_1_0_2() {
        return
                "Now updated to 26.2!"
                        + nextParagraph

                        + bold("TERRAIN GENERATION") + nextLine
                        + "• Verixium Fluid Lakes generate on the surface and underground." + nextLine
                        + "• Slight change to Verdant Moss generation (block tags, placement rules)."
                        + nextParagraph

                        + "Version numbers now use the Minecraft version as a suffix.";
    }
    public static String ver_1_0_1_200() {
        return
                bold("ADDITIONS") + nextLine
                        + "• /totvw effects_handbook and /totvw enchantments_handbook. In survival, once per respawn."
                        + nextParagraph

                        + bold("ENCHANTMENT UPDATES") + nextLine
                        + "• Ignition: Wolf ignores freezing damage. At level 3+, small chance to break Powder Snow it is in." + nextLine
                        + "• Gnawing: The owner is healed based on their damageType of Protection enchantment."
                        + nextParagraph

                        + bold("BLOCK & ENTITY UPDATES") + nextLine
                        + "• Lodestone Wind Core drops Verixium Powder residue if broken with energy left." + nextLine
                        + "• Its buff amplifier scales with difficulty. Above 60000 energy, range is 1.5x, but close entities (except wolves) without strong Protection are hit by its pulse." + nextLine
                        + "• Verdant Moss can be bonemealed." + nextLine
                        + "• Verixium Fluid converts to a entityID much more slowly." + nextLine
                        + "• All Verdant villagers with a profession offer a random discount every 24 minutes."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Added a duration limit to Lodestone Wind Core effects." + nextLine
                        + "• The Blessing notifier now shows who triggered it.";
    }
    public static String ver_1_0_1_100() {
        return
                bold("QUICK FIX") + nextLine
                        + "• Wolf entering death and alive states at once, looping the death animation." + nextLine
                        + "• Lodestone Wind Core remaining energy calculation."
                        + nextParagraph

                        + bold("CHANGES") + nextLine
                        + "• Right-click your wolf with a bed to set a Return Point, used after Benediction revival when you are not accessible." + nextLine
                        + "• Some enchantment effects are shared with a nearby baby wolf." + nextLine
                        + "• Option to hide the Atrocity Counter (disabled by default)." + nextLine
                        + "• New Lodestone Wind Core texture." + nextLine
                        + "• Updated Verdant Mountains grass color and removed the sky tint.";
    }
    public static String ver_1_0_1() {
        return
                bold("ADDITIONS") + nextLine
                        + "• Mending: Successful attacks repair wolf armor, more efficiently with Benediction." + nextLine
                        + "• Lodestone Wind Core: Buffs players and wolves, damages enemies. Activate with Verixium Paper; fuel with Wind Charges or Verixium Powder (Block)." + nextLine
                        + "• Verdant Spruce Storage Box." + nextLine
                        + "• Benediction Stack: A Totem of Undying given to a wolf with Benediction lets it revive itself." + nextLine
                        + "• Revival by Proxy: A nearby wolf with more than 1 stack can revive you." + nextLine
                        + "• Ancient Verdant Pillars and Underground Command Posts." + nextLine
                        + "• Atrocity Counter (Experimental)."
                        + nextParagraph

                        + bold("FIXES & CHANGES") + nextLine
                        + "• Organized mod options (config file or Mod Menu)." + nextLine
                        + "• Plants no longer replace Verdant Village blocks." + nextLine
                        + "• Verdant status now applies on spawn and is inherited by babies." + nextLine
                        + "• Trust System removed due to complexity.";
    }
    public static String ver_1_0_1_beta() {
        return
                bold("EXPERIMENTAL") + nextLine
                        + "• Download the Release version, as there are substantial changes." + nextLine
                        + "• Trust System: Right-click an entity with Verixium Powder." + nextLine
                        + "• Wolf Damage Distribution: Armor takes 75% of damage, wolf takes 25% (enabled by default)."
                        + nextParagraph

                        + bold("FIXES") + nextLine
                        + "• Added Tipped Arrow translation keys for the new effects." + nextLine
                        + "• Fixed some tooltip issues.";
    }
}