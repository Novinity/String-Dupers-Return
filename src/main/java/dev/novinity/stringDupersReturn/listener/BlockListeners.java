package dev.novinity.stringDupersReturn.listener;

import dev.novinity.stringDupersReturn.StringDupersReturn;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.type.Tripwire;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class BlockListeners implements Listener {
    // Called when water flows
    @EventHandler
    public void onBlockFromTo(BlockFromToEvent event) {
        // Make sure the block it's heading to that was broken is an attached tripwire
        if (event.getToBlock().getType() != Material.TRIPWIRE) return;
        if (!(event.getToBlock().getBlockData() instanceof Tripwire tripwire)) return;
        if (!tripwire.isAttached()) return;

        // Check if the block that it's coming from is a waterlogged trapdoor
        Block trapdoor = event.getBlock();
        if (!trapdoor.getType().toString().toUpperCase().contains("TRAPDOOR") || !(trapdoor.getBlockData() instanceof Waterlogged wl) || !wl.isWaterlogged()) return;

        // Stop the tripwire from being broken
        event.setCancelled(true);

        try {
            // Spawn a random amount of string within the bounds at the tripwire location
            event.getToBlock().getWorld().dropItem(event.getToBlock().getLocation(), new ItemStack(Material.STRING, 2));

            // Delayed to ensure timing
            Bukkit.getScheduler().runTaskLater(StringDupersReturn.getInstance(), new Runnable() {
                @Override
                public void run() {
                    // Unpower the tripwire and force the block state to update -- this patches the issue where a powered tripwire prevented string from continuing to duplicate.
                    tripwire.setPowered(false);
                    event.getToBlock().setBlockData(tripwire, true);
                    event.getToBlock().getState().update(true);
                    // Play the sound every 5 ticks.
                    event.getToBlock().getWorld().playSound(event.getToBlock().getLocation(), Sound.BLOCK_TRIPWIRE_CLICK_ON, 0.4f, 0.6f);
                }
            }, 5L);
        } catch (Exception e) {
        }
    }

    // Prevents tripwires from being broken with shears.
    // Does nothing functionally, just added this to help mitigate confusion around the difference between Fabric and Spigot.
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        // Ensure the block is an attached tripwire and the player is holding shears.
        if (event.getBlock().getType() != Material.TRIPWIRE) return;
        if (event.getPlayer().getInventory().getItemInMainHand().getType() != Material.SHEARS) return;
        if (!(event.getBlock().getBlockData() instanceof Tripwire tripwire)) return;
        if (!tripwire.isAttached()) return;
        // Stop the event.
        event.setCancelled(true);
    }
}
