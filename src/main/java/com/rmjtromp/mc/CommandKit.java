package com.rmjtromp.mc;

import com.google.common.base.Preconditions;
import com.rmjtromp.ReflectionKit;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.Map.Entry;

public final class CommandKit {

    private static Map<String, org.bukkit.command.Command> knownCommands = null;

    public static Map<String, org.bukkit.command.Command> getKnownCommands() {
        return new HashMap<>(_getKnownCommands());
    }

    private static Map<String, org.bukkit.command.Command> _getKnownCommands() {
        if (knownCommands != null) return knownCommands;
        return knownCommands = ReflectionKit.query(Bukkit.getServer().getPluginManager())
            .field("commandMap").query()
            .field("knownCommands").get();
    }

    public static org.bukkit.command.Command unregisterCommand(String command) {
        Objects.requireNonNull(command, "Command name cannot be null");
        if(command.isEmpty()) throw new IllegalArgumentException("Command name cannot be empty");
        return _getKnownCommands().remove(command);
    }

    public static List<org.bukkit.command.Command> unregisterCommand(Plugin plugin) {
        Objects.requireNonNull(plugin, "Plugin cannot be null");

        List<org.bukkit.command.Command> commands = new ArrayList<>();
        for (Entry<String, org.bukkit.command.Command> entry : getKnownCommands().entrySet()) {
            String key = entry.getKey();
            org.bukkit.command.Command command = entry.getValue();

            if(command instanceof PluginCommand) {
                if(plugin.equals(((PluginCommand) command).getPlugin())) {
                    if(_getKnownCommands().remove(key, command)) {
                        commands.add(command);
                    }
                }
            }
        }

        return commands;
    }

    public static void unregisterCommand(org.bukkit.command.Command command) {
        Objects.requireNonNull(command, "Command cannot be null");
        _getKnownCommands().entrySet().stream().filter(entry -> entry.getValue().equals(command))
            .forEach(entry -> _getKnownCommands().remove(entry.getKey()));
    }

    public static void registerCommand(String plugin, org.bukkit.command.Command command, boolean overwrite) {
        Objects.requireNonNull(plugin, "Plugin name cannot be null");
        Objects.requireNonNull(command, "Command cannot be null");

        if(command instanceof Command) {
            CommandExecutor executor = ((Command) command).getExecutor();
            Objects.requireNonNull(executor, "Command executor cannot be null");
        }

        if(!(plugin.isEmpty() || plugin.matches("^[A-Za-z0-9_.-]+$")))
            throw new IllegalArgumentException("Plugin name must be alphanumeric, dot, underscore, or hyphen");

        if(overwrite) {
            _getKnownCommands().put(command.getName(), command);
            if(!plugin.isEmpty()) _getKnownCommands().put(plugin + ":" + command.getName(), command);
        } else {
            _getKnownCommands().putIfAbsent(command.getName(), command);
            if(!plugin.isEmpty()) _getKnownCommands().putIfAbsent(plugin + ":" + command.getName(), command);
        }
    }

    public static void registerCommand(Plugin plugin, org.bukkit.command.Command command, boolean overwrite) {
        Objects.requireNonNull(plugin, "Plugin cannot be null");
        registerCommand(plugin.getName(), command, overwrite);
    }

    public static void registerCommand(String plugin, org.bukkit.command.Command command) {
        registerCommand(plugin, command, false);
    }

    public static void registerCommand(Plugin plugin, org.bukkit.command.Command command) {
        registerCommand(plugin, command, false);
    }

    public static void registerCommand(org.bukkit.command.Command command, boolean overwrite) {
        if(command instanceof PluginCommand) {
            Plugin plugin = ((PluginCommand) command).getPlugin();
            registerCommand(plugin, command, overwrite);
            return;
        }

        registerCommand("", command, overwrite);
    }

    public static void registerCommand(org.bukkit.command.Command command) {
        registerCommand(command, false);
    }

    public static Command createCommand(String name) {
        return new Command(name);
    }

    @SuppressWarnings("NullableProblems")
    public static final class Command extends org.bukkit.command.Command {

        @Getter
        private CommandExecutor executor;

        @Getter
        private TabCompleter tabCompleter;

        private Command(String name) {
            super(name);
            Objects.requireNonNull(executor, "Executor cannot be null");
            this.usageMessage = "";
        }

        public boolean execute(CommandSender sender, String commandLabel, String[] args) {
            boolean success = false;
            if (!this.testPermission(sender)) {
                return true;
            } else {
                try {
                    success = this.executor.onCommand(sender, this, commandLabel, args);
                } catch (Throwable ex) {
                    throw new CommandException("Unhandled exception executing command '" + commandLabel + "'", ex);
                }

                if (!success && !this.usageMessage.isEmpty()) {
                    for(String line : this.usageMessage.replace("<command>", commandLabel).split("\n")) {
                        sender.sendMessage(line);
                    }
                }

                return success;
            }
        }

        public Command setExecutor(CommandExecutor executor) {
            Objects.requireNonNull(executor, "Executor cannot be null");
            this.executor = executor;
            return this;
        }

        public Command setTabCompleter(TabCompleter completer) {
            this.tabCompleter = completer;
            return this;
        }

        public Command setAliases(String...alias) {
            this.setAliases(Arrays.asList(alias));
            return this;
        }

        public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws CommandException, IllegalArgumentException {
            Preconditions.checkArgument(sender != null, "Sender cannot be null");
            Preconditions.checkArgument(args != null, "Arguments cannot be null");
            Preconditions.checkArgument(alias != null, "Alias cannot be null");
            List<String> completions = null;

            try {
                if (this.tabCompleter != null) {
                    completions = this.tabCompleter.onTabComplete(sender, this, alias, args);
                }

                if (completions == null && this.executor instanceof TabCompleter) {
                    completions = ((TabCompleter)this.executor).onTabComplete(sender, this, alias, args);
                }
            } catch (Throwable ex) {
                StringBuilder message = new StringBuilder();
                message.append("Unhandled exception during tab completion for command '/").append(alias).append(' ');

                for(String arg : args) {
                    message.append(arg).append(' ');
                }

                message.deleteCharAt(message.length() - 1).append("'");
                throw new CommandException(message.toString(), ex);
            }

            return completions == null ? super.tabComplete(sender, alias, args) : completions;
        }

        public String toString() {
            StringBuilder stringBuilder = new StringBuilder(super.toString());
            stringBuilder.deleteCharAt(stringBuilder.length() - 1).append(')');
            return stringBuilder.toString();
        }

        public void register(Plugin plugin, boolean overwrite) {
            registerCommand(plugin, this, overwrite);
        }

        public void register(String plugin, boolean overwrite) {
            registerCommand(plugin, this, overwrite);
        }

        public void register(Plugin plugin) {
            registerCommand(plugin, this);
        }

        public void register(String plugin) {
            registerCommand(plugin, this);
        }

        public void register(boolean overwrite) {
            registerCommand(this, overwrite);
        }

        public void register() {
            registerCommand(this);
        }

        public void unregister() {
            unregisterCommand(this);
        }

    }

}