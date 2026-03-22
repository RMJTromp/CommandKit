# CommandKit
CommandKit is a lightweight Java library for Minecraft Spigot plugin developers that enables dynamic command registration, unregistration, and management at runtime — no server restart required.

**Required Java Version:** Java 8+

# Features
- Register and unregister commands at runtime
- Overwrite existing commands or register non-destructively
- Plugin-namespaced command registration (e.g. `myplugin:mycommand`)
- Built-in permission checking and usage message handling
- Tab completion support with executor fallback
- Fluent API for command creation, registration, and configuration
- Access Bukkit's full known commands map

# Installation (Maven)
Add the RMJTromp releases repository and the Spigot repository:

```xml
<repository>
  <id>rmjtromp-releases</id>
  <name>RMJTromp</name>
  <url>https://repo.rmjtromp.com/releases</url>
</repository>
```

Then add CommandKit:

```xml
<dependency>
  <groupId>com.rmjtromp.mc</groupId>
  <artifactId>CommandKit</artifactId>
  <version>VERSION</version>
</dependency>
```

# Clone
```bash
git clone https://github.com/RMJTromp/CommandKit.git
cd CommandKit
```

# Build
```bash
mvn clean package
```

Run tests:
```bash
mvn test
```

# Quick Example
```java
import com.rmjtromp.mc.CommandKit;

// Create and register a command
CommandKit.createCommand("greet")
    .setExecutor((sender, cmd, label, args) -> {
        sender.sendMessage("Hello, " + (args.length > 0 ? args[0] : "world") + "!");
        return true;
    })
    .register(plugin);

// Unregister a command by name
CommandKit.unregisterCommand("greet");

// Unregister all commands from a plugin
CommandKit.unregisterCommand(plugin);

// Overwrite an existing command
CommandKit.createCommand("help")
    .setExecutor((sender, cmd, label, args) -> {
        sender.sendMessage("Custom help!");
        return true;
    })
    .register(plugin, true);

// Get all known commands
Map<String, Command> commands = CommandKit.getKnownCommands();
```

# License
This project is subject to the [GNU General Public License v3.0](./LICENSE). This does only apply for source code located directly in this clean repository.
For those who are unfamiliar with the license, here is a summary of its main points. This is by no means legal advice nor legally binding.
You are allowed to
- use
- share
- modify

this project entirely or partially for free and even commercially. However, please consider the following:

- **You must disclose the source code of your modified work and the source code you took from this project. This means you are not allowed to use code from this project (even partially) in a closed-source (or even obfuscated) application.**
- **Your modified application must also be licensed under the GPL**

Do the above and share your source code with everyone; just like we do.
