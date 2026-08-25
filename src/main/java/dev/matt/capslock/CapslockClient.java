package dev.matt.capslock;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CapslockClient implements ClientModInitializer {
    private static final String MOD_ID = "capslock";
    private static final String XAERO_WAYPOINT_PREFIX = "xaero-waypoint:";

    private final CapslockConfig config = CapslockConfig.load();

    @Override
    public void onInitializeClient() {
        ClientSendMessageEvents.MODIFY_CHAT.register(this::modifyChatMessage);
        ClientSendMessageEvents.MODIFY_COMMAND.register(this::modifyCommandMessage);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal(MOD_ID)
                .then(ClientCommands.literal("on")
                    .executes(context -> {
                        setEnabled(true);
                        return Command.SINGLE_SUCCESS;
                    }))
                .then(ClientCommands.literal("off")
                    .executes(context -> {
                        setEnabled(false);
                        return Command.SINGLE_SUCCESS;
                    }))
                .then(ClientCommands.literal("toggle")
                    .executes(context -> {
                        toggle();
                        return Command.SINGLE_SUCCESS;
                    }))
                .then(ClientCommands.literal("lower")
                    .executes(context -> {
                        setMode(CapslockConfig.Mode.LOWER);
                        return Command.SINGLE_SUCCESS;
                    }))
                .then(ClientCommands.literal("first")
                    .executes(context -> {
                        setMode(CapslockConfig.Mode.PRESERVE);
                        return Command.SINGLE_SUCCESS;
                    }))
                .then(ClientCommands.literal("map")
                    .then(ClientCommands.argument("name", StringArgumentType.word())
                        .then(ClientCommands.argument("customName", StringArgumentType.greedyString())
                            .executes(context -> {
                                setNameMapping(
                                    StringArgumentType.getString(context, "name"),
                                    StringArgumentType.getString(context, "customName")
                                );
                                return Command.SINGLE_SUCCESS;
                            }))))
                .executes(context -> {
                    sendFeedback(statusMessage());
                    return Command.SINGLE_SUCCESS;
                }))
        );
    }

    private String modifyChatMessage(String message) {
        if (!config.enabled()) {
            return message;
        }

        return applyMode(message);
    }

    private String modifyCommandMessage(String command) {
        if (!config.enabled()) {
            return command;
        }

        if (startsWithCommand(command, "msg")) {
            return transformMsgCommand(command);
        }

        if (startsWithCommand(command, "r")) {
            return transformReplyCommand(command);
        }

        return command;
    }

    private String transformMsgCommand(String command) {
        int index = "msg".length();

        if (index >= command.length() || !Character.isWhitespace(command.charAt(index))) {
            return command;
        }

        while (index < command.length() && Character.isWhitespace(command.charAt(index))) {
            index++;
        }

        if (index >= command.length()) {
            return command;
        }

        while (index < command.length() && !Character.isWhitespace(command.charAt(index))) {
            index++;
        }

        while (index < command.length() && Character.isWhitespace(command.charAt(index))) {
            index++;
        }

        if (index >= command.length()) {
            return command;
        }

        return command.substring(0, index) + applyMode(command.substring(index));
    }

    private String transformReplyCommand(String command) {
        int index = "r".length();

        if (index >= command.length() || !Character.isWhitespace(command.charAt(index))) {
            return command;
        }

        while (index < command.length() && Character.isWhitespace(command.charAt(index))) {
            index++;
        }

        if (index >= command.length()) {
            return command;
        }

        return command.substring(0, index) + applyMode(command.substring(index));
    }

    private boolean startsWithCommand(String command, String commandName) {
        return command.length() == commandName.length() && command.equals(commandName)
            || command.length() > commandName.length()
            && command.startsWith(commandName)
            && Character.isWhitespace(command.charAt(commandName.length()));
    }

    private String applyMode(String message) {
        if (message.startsWith(XAERO_WAYPOINT_PREFIX)) {
            return message;
        }

        String transformed = config.mode() == CapslockConfig.Mode.LOWER
            ? SentenceCapitalizer.toLower(message)
            : SentenceCapitalizer.capitalizeSentenceStarts(message);

        return applyNameMap(transformed);
    }

    private String applyNameMap(String message) {
        String transformed = message;

        for (Map.Entry<String, String> entry : config.nameMap().entrySet()) {
            transformed = replaceWholeWordIgnoreCase(transformed, entry.getKey(), entry.getValue());
        }

        return transformed;
    }

    private String replaceWholeWordIgnoreCase(String input, String search, String replacement) {
        if (search.isEmpty()) {
            return input;
        }

        Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(search) + "\\b");
        Matcher matcher = pattern.matcher(input);
        return matcher.replaceAll(Matcher.quoteReplacement(replacement));
    }

    private void toggle() {
        setEnabled(!config.enabled());
    }

    private void setEnabled(boolean enabled) {
        config.setEnabled(enabled);
        config.save();
        sendFeedback(statusMessage());
    }

    private void setMode(CapslockConfig.Mode mode) {
        config.setEnabled(true);
        config.setMode(mode);
        config.save();
        sendFeedback(statusMessage());
    }

    private void setNameMapping(String name, String customName) {
        config.putNameMapping(name.toLowerCase(Locale.ROOT), customName);
        config.save();
        sendFeedback(Component.literal("CAPSlock maps '" + name + "' to '" + customName + "'."));
    }

    private Component statusMessage() {
        String state = config.enabled() ? "enabled" : "disabled";
        String mode = config.mode() == CapslockConfig.Mode.LOWER ? "lower" : "first";
        return Component.literal("CAPSlock is " + state + " (" + mode + " mode).");
    }

    private void sendFeedback(Component message) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null) {
            return;
        }

        client.player.sendSystemMessage(message);
    }
}
