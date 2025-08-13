import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import csem.CSEMachine;
import parser.AST;
import parser.Parser;
import scanner.Scanner;

public class myrpal {
  // The main method is the entry point of the program.
  public static void main(String[] args) {
    boolean listFlag = false;
    boolean astFlag = false;
    boolean stFlag = false;
    boolean helpFlag = false;

    // Initialize the fileName variable to an empty string.
    String fileName = "";

    // The 'AST' variable will store the Abstract Syntax Tree of the RPAL program.
    AST ast = null;

    // Loop through the command-line arguments and set appropriate flags.
    for (String cmdOption : args) {
      if (cmdOption.equals("-l"))
        listFlag = true;
      else if (cmdOption.equals("-ast"))
        astFlag = true;
      else if (cmdOption.equals("-st"))
        stFlag = true;
      else if(cmdOption.equals("-h"))
        helpFlag = true;
      else
        fileName = cmdOption;
    }

    // If the help flag is set, print the usage instructions and exit.
    if (helpFlag) {
      System.out.println("Usage: myrpal [options] <file>");
      System.out.println("Options:");
      System.out.println("  -l       : List the input program.");
      System.out.println("  -ast     : Print the Abstract Syntax Tree (AST).");
      System.out.println("  -st      : Standardize the AST and print it.");
      System.out.println("  -h       : Show this help message.");
      return;
    }

    // If no file is specified and no output options are set, prompt the user to
    // specify a file.
    if (fileName.isEmpty()) {
      System.out.println("Please specify a file. Use -h for help.");
      return;
    }

    // If the list flag is set, print the input program listing.
    if (listFlag) {
      printInputListing(fileName);
      return;
    }

    // Build the Abstract Syntax Tree (AST) from the program in the specified file.
    ast = buildAST(fileName, true);

    // If the AST flag is set, print the AST of the program.
    if (astFlag) {
      printAST(ast);
      return;
    }

    // Standardize the AST.
    ast.standardize();

    // If the standardization flag is set, print the standardized AST.
    if (stFlag) {
      printAST(ast);
      return;
    }

    // If no output options are set, build the AST, standardize it, and evaluate it.
    evaluateST(ast);
  }

  // Evaluate the AST using the CSEMachine and display the result.
  private static void evaluateST(AST ast) {
    CSEMachine csem = new CSEMachine(ast);
    csem.evaluateProgram();
    System.out.println();
  }

  // Print the input program listing from the specified file.
  // This method reads the file line by line and prints each line to the console.
  private static void printInputListing(String fileName) {
    BufferedReader buffer = null;
    try {
      buffer = new BufferedReader(new InputStreamReader(new FileInputStream(new File(fileName))));
      String s = "";
      while ((s = buffer.readLine()) != null) {
        System.out.println(s);
      }
    } catch (FileNotFoundException e) {
      System.out.println("File " + fileName + " not found.");
    } catch (IOException e) {
      System.out.println("Error reading from file " + fileName);
    } finally {
      try {
        if (buffer != null)
          buffer.close();
      } catch (IOException e) {
      }
    }
  }

  // Build the Abstract Syntax Tree (AST) from the RPAL program in the specified
  // file.
  private static AST buildAST(String fileName, boolean printOutput) {
    AST ast = null;
    try {
      Scanner scanner = new Scanner(fileName);
      Parser parser = new Parser(scanner);
      ast = parser.buildAST();
    } catch (IOException e) {
      System.out.println("ERROR: Could not read from file: " + fileName);
    }
    return ast;
  }

  // Print the Abstract Syntax Tree (AST) of the RPAL program.
  private static void printAST(AST ast) {
    ast.print();
  }

}
