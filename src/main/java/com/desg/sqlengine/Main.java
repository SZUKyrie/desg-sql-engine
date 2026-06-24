package com.desg.sqlengine;

import com.desg.sqlengine.cli.CommandRouter;
import com.desg.sqlengine.cli.JsonOutput;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println(JsonOutput.error("No command specified. Usage: rewrite|batch|validate|meta"));
            System.exit(1);
            return;
        }

        try {
            String result = CommandRouter.route(args);
            System.out.println(result);
            System.exit(0);
        } catch (Exception e) {
            System.err.println("Internal error: " + e.getMessage());
            System.out.println(JsonOutput.error("Internal engine error: " + e.getMessage()));
            System.exit(1);
        }
    }
}
