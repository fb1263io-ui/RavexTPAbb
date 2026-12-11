
package me.ravex.ravextpa;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class RavexTPA extends JavaPlugin {
    private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

    @Override
    public void onEnable() {
        getLogger().info("RavexTPA enabled. Commands: /ravextpa tpa and /ravextpa tpahere");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(Component.text("Use /ravextpa tpa or /ravextpa tpahere", NamedTextColor.RED));
            return true;
        }

        String mode = args[0].toLowerCase(Locale.ROOT);
        if (mode.equals("tpa")) {
            openInput(player, false);
        } else if (mode.equals("tpahere")) {
            openInput(player, true);
        } else {
            player.sendMessage(Component.text("Use /ravextpa tpa or /ravextpa tpahere", NamedTextColor.RED));
        }
        return true;
    }

    private void openInput(Player player, boolean here) {
        String title = here ? "RavexSMP - TPAHere" : "RavexSMP - TPA";
        String description = here
                ? "Enter the player who you want to teleport to you."
                : "Enter the player you want to teleport to.";

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text(title, NamedTextColor.AQUA))
                        .body(List.of(
                                io.papermc.paper.registry.data.dialog.body.DialogBody
                                        .plainMessage(Component.text(description, NamedTextColor.GRAY))
                        ))
                        .inputs(List.of(
                                DialogInput.text("target", Component.text("Player Name", NamedTextColor.WHITE))
                                        .labelVisible(true)
                                        .initial("")
                                        .maxLength(16)
                                        .width(300)
                                        .build()
                        ))
                        .canCloseWithEscape(true)
                        .build())
                .type(DialogType.confirmation(
                        ActionButton.builder(Component.text("Confirm", NamedTextColor.AQUA))
                                .tooltip(Component.text("Send teleport request", NamedTextColor.GRAY))
                                .action(DialogAction.customClick((view, audience) -> {
                                    if (!(audience instanceof Player clicker)) {
                                        return;
                                    }

                                    String target = view.getText("target");
                                    if (target == null || !PLAYER_NAME.matcher(target).matches()) {
                                        clicker.sendMessage(Component.text(
                                                "Enter a valid Minecraft player name (1-16 letters, numbers, or underscores).",
                                                NamedTextColor.RED));
                                        return;
                                    }

                                    if (Bukkit.getPlayerExact(target) == null) {
                                        clicker.sendMessage(Component.text("That player is not online.", NamedTextColor.RED));
                                        return;
                                    }

                                    String tpaCommand = here ? "tpahere " : "tpa ";
                                    clicker.performCommand(tpaCommand + target);
                                }, ClickCallback.Options.builder().uses(1).build()))
                                .build(),
                        ActionButton.builder(Component.text("Cancel", NamedTextColor.RED))
                                .tooltip(Component.text("Close this window", NamedTextColor.GRAY))
                                .build()
                ))
        );

        player.showDialog(dialog);
    }
}
