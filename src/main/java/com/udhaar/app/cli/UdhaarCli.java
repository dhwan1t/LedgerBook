package com.udhaar.app.cli;

import com.udhaar.app.cli.commands.*;
import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * Main CLI entry point for Udhaar Ledger Assistant.
 */
@Command(name = "udhaar", description = "Udhaar Ledger Assistant - Manage informal credit transactions", version = "1.0.0-MVP", mixinStandardHelpOptions = true, subcommands = {
        AddContactCommand.class,
        ListContactsCommand.class,
        AddTransactionCommand.class,
        AttachProofCommand.class,
        ListPendingCommand.class,
        ConfirmCommand.class,
        RejectCommand.class,
        ExportBackupCommand.class,
        RestoreBackupCommand.class,
        SampleDataLoadCommand.class,
        InitDbCommand.class
})
public class UdhaarCli implements Runnable {

    @Override
    public void run() {
        // Show help when no subcommand is provided
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new UdhaarCli()).execute(args);
        System.exit(exitCode);
    }
}
