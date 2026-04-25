package net.peacefulcraft.cowbot.commands;

import java.sql.SQLException;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.peacefulcraft.cowbot.CowBot;
import net.peacefulcraft.cowbot.Database;

public class DiscordCommand extends Command {

  public DiscordCommand() {
    super("discord", null, new String[] {});
  }

  @Override
  public void execute(CommandSender sender, String[] args) {
    if (!(sender instanceof ProxiedPlayer)) {
      sender.sendMessage(CowBot.generateTextComponent("This command can only be used in-game."));
      return;
    }

    ProxiedPlayer player = (ProxiedPlayer) sender;

    if (args.length < 1) {
      player.sendMessage(CowBot.generateTextComponent("Usage: /discord link|unlink"));
      return;
    }

    if (args[0].equalsIgnoreCase("link")) {
      handleLink(player);
      return;
    }

    if (args[0].equalsIgnoreCase("unlink")) {
      handleUnlink(player);
      return;
    }

    player.sendMessage(CowBot.generateTextComponent("Unknown argument. Usage: /discord link|unlink"));
  }

  private void handleLink(ProxiedPlayer player) {
    if (CowBot.getHikariPool() == null || !CowBot.getHikariPool().isAlive()) {
      player.sendMessage(CowBot.generateTextComponent("Linking is not configured (database unavailable)."));
      return;
    }

    try {
      if (Database.isMinecraftAccountLinked(player)) {
        player.sendMessage(CowBot.generateTextComponent("Your account is already linked."));
        return;
      }

      Database.removeExpiredLinkCodes();
      String code = Database.createLinkCode(player);

      BaseComponent[] message = new BaseComponent[] {
        CowBot.generateTextComponent("To link your Discord account, DM the CowBot on Discord with this code: "),
        new TextComponent(code)
      };
      player.sendMessage(message);
    } catch (SQLException e) {
      CowBot.logError("Error creating link code: " + e.getMessage());
      player.sendMessage(CowBot.generateTextComponent("An error occurred creating your link code. Try again later."));
    }
  }

  private void handleUnlink(ProxiedPlayer player) {
    if (CowBot.getHikariPool() == null || !CowBot.getHikariPool().isAlive()) {
      player.sendMessage(CowBot.generateTextComponent("Unlinking is not configured (database unavailable)."));
      return;
    }

    try {
      if (!Database.isMinecraftAccountLinked(player)) {
        player.sendMessage(CowBot.generateTextComponent("Your account is not linked."));
        return;
      }

      boolean unlinked = Database.unlinkAccount(player);
      if (unlinked) {
        player.sendMessage(CowBot.generateTextComponent("Your account has been unlinked."));
      } else {
        player.sendMessage(CowBot.generateTextComponent("Unable to unlink your account (no link found)."));
      }
    } catch (SQLException e) {
      CowBot.logError("Error unlinking account: " + e.getMessage());
      player.sendMessage(CowBot.generateTextComponent("An error occurred unlinking your account. Try again later."));
    }
  }
}
