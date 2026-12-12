package com.igalstudios;

import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.awt.event.KeyEvent;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import java.io.IOException;


public class Main {
    static int AllowAudio;
    final static int AmountOfIntegers=24;
    private static final String VERSION_URL = "https://www.dropbox.com/scl/fi/imr0shfthgcqh8gvq2zxg/LatestVersion.txt?rlkey=mh6hlp8fi5msbbk92miuwioxa&st=9c7eihla&dl=1";  //site on which is the file to check the version
    private static final String CURRENT_VERSION = "2.0 beta 1";
    static Scanner number = new Scanner(System.in);
    private static final String RESOURCE_NAME = "save.txt";
    private static Path writableSaveFile;

    private static void initializeWritableSaveFile() throws IOException {
        // Determine the path to the writable location (e.g., user home directory)
        Path userHome = Paths.get(System.getProperty("user.home"));
        Path appDirectory = userHome.resolve(".BrickAvoidanceGame"); // Your application directory
        Files.createDirectories(appDirectory); // Create directories if they do not exist
        writableSaveFile = appDirectory.resolve(RESOURCE_NAME);

        // Copy resource to writable location if it does not exist
        if (!Files.exists(writableSaveFile)) {
            try (InputStream inputStream = Main.class.getClassLoader().getResourceAsStream(RESOURCE_NAME)) {
                if (inputStream == null) {
                    throw new RuntimeException("Resource not found: " + RESOURCE_NAME);
                }
                Files.copy(inputStream, writableSaveFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static void modifySaveFile(int whereToChange, String newValue) {
        try {
            if (writableSaveFile == null) {
                initializeWritableSaveFile();
            }

            // Read the file content
            String fileContent = new String(Files.readAllBytes(writableSaveFile), StandardCharsets.UTF_8);

            // Split and modify content
            String[] parts = fileContent.split("_", -1);
            if (whereToChange >= 0 && whereToChange < parts.length) {
                parts[whereToChange] = newValue;
            }
            String updatedContent = String.join("_", parts);

            // Write the updated content back
            Files.write(writableSaveFile, updatedContent.getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING);

            // Load updated data
            LoadSystem(false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    static String[] FinalDataArr;
    public static void LoadSystem(boolean ShowTextMessages) {
        try {
            if (writableSaveFile == null) {
                initializeWritableSaveFile();
            }

            // Initialize with the correct amount of integers
            FinalDataArr = new String[AmountOfIntegers];
            StringBuilder stringData = new StringBuilder();

            BufferedReader reader = Files.newBufferedReader(writableSaveFile, StandardCharsets.UTF_8);
                if (ShowTextMessages) {
                    System.out.println("[save file has been located! reading..  (1/2)]");
                }
                int data = reader.read();
                for (int i = 0; i < AmountOfIntegers; i++) {
                    // Build the string for each number
                    while (data != '_' && data != -1) {
                        stringData.append((char) data);
                        data = reader.read();
                    }

                    // Check if stringData is not empty before parsing
                    if (!stringData.isEmpty()) {
                        FinalDataArr[i] = stringData.toString();
                    } else {
                        FinalDataArr[i] = null;
                    }
                    stringData = new StringBuilder();  // Reset for next integer

                    if (data == -1) {
                        break;  // End of file reached
                    }

                    data = reader.read();  // Prepare for next iteration
                }

                reader.close();

                if (FinalDataArr == null || Integer.parseInt(FinalDataArr[0]) == -1) {
                    throw new RuntimeException("Invalid save file content");
                }

                // Assign values from the loaded data
                AllowAudio = Integer.parseInt(FinalDataArr[0]);
                score = Integer.parseInt(FinalDataArr[1]);
                MaxScore = Integer.parseInt(FinalDataArr[2]);
                cash = Integer.parseInt(FinalDataArr[3]);
                PlayerChar = new ElementGlobal(FinalDataArr[4].charAt(0));
                System.arraycopy(FinalDataArr, 5, slots, 0, slots.length);
                System.arraycopy(FinalDataArr, 14, achievementControl, 0, achievementControl.length);

                //print
//                for (String str : FinalDataArr) {
//                    System.out.print(str);
//                }
//                System.out.println();

                if (ShowTextMessages) {
                    System.out.println("[the save has been loaded successfully! (2/2)]");
                }
            } catch(IOException | NumberFormatException e){
                System.out.println("[for some reason the save file has been corrupted :( check its integrity!]");
                System.out.println("the default save should look like the content within the {} brackets: ");
                System.out.println("{1_0_0_0_@____________________}");
                System.out.println("try to copy the content within the {} brackets into save.txt and try again]");
                System.out.println();
                System.out.println("-----------------------");
                System.out.println("Press Enter to exit");
                System.out.println("-----------------------");
                number.nextLine();
                System.exit(1);
            }

        }


    static Clip clip;

    public static void setAudio(int audioSetting) {
        if (audioSetting == 1) {
            // Turn audio on
            startAudio();
            System.out.println("[Audio is turned on]");
        } else if (audioSetting == 0) {
            // Turn audio off
            stopAudio();
            System.out.println("[Audio is turned off]");
        } else {
            System.out.println("[Invalid audio setting: " + audioSetting + ". Use 0 for off, 1 for on.]");
        }
    }

    public static void startAudio() {
        try {
            if (clip == null || !clip.isRunning()) {

                // Load the audio resource as a stream
                InputStream audioStream = new BufferedInputStream(
                        Objects.requireNonNull(Main.class.getClassLoader().getResourceAsStream("BrickAvoidanceMusic.wav"))
                );
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioStream);

                clip = AudioSystem.getClip();
                clip.open(audioInputStream);
                clip.start();
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception e) {
            System.out.println("[Failed to start audio: " + e.getMessage() + "]");
        }
    }

    public static void stopAudio() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }

    public static int getAudioLength(String sampleName)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {

        // Define the file path
        File file = new File("src/main/resources/" + sampleName);

        // Ensure the file exists
        if (!file.exists()) {
            throw new IOException("Audio file not found: " + file.getAbsolutePath());
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
             Clip clip = AudioSystem.getClip()) {

            clip.open(audioStream);

            // Calculate the length in milliseconds and cast to int
            long frameLength = clip.getFrameLength();
            float frameRate = clip.getFormat().getFrameRate();

            // Close the clip after retrieving the length
            clip.close();

            return (int) ((frameLength * 1000.0) / frameRate);
        }
    }

    public static void processKeyPress(char keyChar) {
        // Implement your logic based on the key press
        //System.out.println("Key Pressed: " + keyChar);
        currentInput=String.valueOf(keyChar);
        // You can add more handling logic here as needed
    }

    public static void processInput(String input) {

        // Process the input as needed
        //System.out.println("Processing inputish: " + input);
        // Add your game logic here based on the input
        // Example: if (input.equals("exit")) { System.exit(0); }

        //currentInput=input;
        //System.out.println("test:"+currentInput);
    }
    public static String getValidatedInput(String minInput, String maxInput, String errorMessage, boolean DoSfx, String inputType) {
        while (true) {
            try {
                String inputStr ="";
                currentInput="";
                while(inputStr.equals("")){
                    inputStr = currentInput.toUpperCase(); // Read input as string and convert to uppercase

                }
                //System.out.println("your inputStr:" +inputStr);

                // Handle numbers only
                if (inputType.equalsIgnoreCase("number") && inputStr.matches("\\d+")) {
                    int input = Integer.parseInt(inputStr); // Convert input to an integer
                    int minNum = Integer.parseInt(minInput);
                    int maxNum = Integer.parseInt(maxInput);

                    if (input < minNum || input > maxNum) {
                        System.out.println(errorMessage);
                        sfx("ErrorSound.wav");
                    } else {
                        if (DoSfx) {
                            sfx("MenuClick.wav");
                        }
                        return inputStr; // Return valid number as string
                    }
                }
                // Handle letters only
                else if (inputType.equalsIgnoreCase("letter") && inputStr.length() == 1 && inputStr.matches("[A-Z]")) {
                    char inputChar = inputStr.charAt(0);

                    if (inputChar < minInput.charAt(0) || inputChar > maxInput.charAt(0)) {
                        System.out.println(errorMessage);
                        sfx("ErrorSound.wav");
                    } else {
                        if (DoSfx) {
                            sfx("MenuClick.wav");
                        }
                        return inputStr; // Return valid letter as string
                    }
                }
                // Handle both numbers and letters
                else if (inputType.equalsIgnoreCase("both")) {
                    if (inputStr.matches("\\d+")) {
                        int input = Integer.parseInt(inputStr); // Convert input to an integer
                        int minNum = Integer.parseInt(minInput);
                        int maxNum = Integer.parseInt(maxInput);

                        if (input < minNum || input > maxNum) {
                            System.out.println(errorMessage);
                            sfx("ErrorSound.wav");
                        } else {
                            if (DoSfx) {
                                sfx("MenuClick.wav");
                            }
                            return inputStr; // Return valid number as string
                        }
                    } else if (inputStr.length() == 1 && inputStr.matches("[A-Z]")) {
                        char inputChar = inputStr.charAt(0);

                        if (inputChar < minInput.charAt(0) || inputChar > maxInput.charAt(0)) {
                            System.out.println(errorMessage);
                            sfx("ErrorSound.wav");
                        } else {
                            if (DoSfx) {
                                sfx("MenuClick.wav");
                            }
                            return inputStr; // Return valid letter as string
                        }
                    } else {
                        System.out.println(errorMessage);
                        sfx("ErrorSound.wav");
                    }
                }
                else {
                    System.out.println(errorMessage);
                    sfx("ErrorSound.wav");
                }
            } catch (InputMismatchException e) {
                System.out.println(errorMessage);
                sfx("ErrorSound.wav");
                number.nextLine(); // Clear invalid input
            }
        }
    }

    // Method to display the logo line by line
    private static void displayLogo(boolean DoAnimation) {
        if (DoAnimation) {
            String[] lines = {
                    " ________  ________  ___  ________  ___  __            ________  ___      ___ ________  ___  ________  ________  ________   ________  _______     ",
                    "|\\   __  \\|\\   __  \\|\\  \\|\\   ____\\|\\  \\|\\  \\         |\\   __  \\|\\  \\    /  /|\\   __  \\|\\  \\|\\   ___ \\|\\   __  \\|\\   ___  \\|\\   ____\\|\\  ___ \\    ",
                    "\\ \\  \\|\\ /\\ \\  \\|\\  \\ \\  \\ \\  \\___|\\ \\  \\/  /|_       \\ \\  \\|\\  \\ \\  \\  /  / | \\  \\|\\  \\ \\  \\ \\  \\_|\\ \\ \\  \\|\\  \\ \\  \\\\ \\  \\ \\  \\___|\\ \\   __/|   ",
                    " \\ \\   __  \\ \\   _  _\\ \\  \\ \\  \\    \\ \\   ___  \\       \\ \\   __  \\ \\  \\/  / / \\ \\  \\\\\\  \\ \\  \\ \\  \\ \\\\ \\ \\   __  \\ \\  \\\\ \\  \\ \\  \\    \\ \\  \\_|/__ ",
                    "  \\ \\  \\|\\  \\ \\  \\\\  \\\\ \\  \\ \\  \\____\\ \\  \\\\ \\  \\       \\ \\  \\ \\  \\ \\    / /   \\ \\  \\\\\\  \\ \\  \\ \\  \\_\\\\ \\ \\  \\ \\  \\ \\  \\\\ \\  \\ \\  \\____\\ \\  \\_|\\ \\",
                    "   \\ \\_______\\ \\__\\\\ _\\\\ \\__\\ \\_______\\ \\__\\\\ \\__\\       \\ \\__\\ \\__\\ \\__/ /     \\ \\_______\\ \\__\\ \\_______\\ \\__\\ \\__\\ \\__\\\\ \\__\\ \\_______\\ \\_______\\",
                    "    \\|_______|\\|__|\\|__|\\|__|\\|_______|\\|__| \\|__|        \\|__|\\|__|\\|__|/       \\|_______|\\|__|\\|_______|\\|__|\\|__|\\|__| \\|__|\\|_______|\\|_______|",
                    "\n",
                    "BY IGALSTUDIOS(TM)"
            };


            for (String line : lines) {
                System.out.println(line);
                try {
                    Thread.sleep(200);  // Adjust delay as needed
                } catch (InterruptedException ignored) {
                    // Handle interrupted exception if necessary
                }
            }
        } else {
            gameDisplay.replaceScreenWith("""
             ________  ________  ___  ________  ___  __            ________  ___      ___ ________  ___  ________  ________  ________   ________  _______     \s
            |\\   __  \\|\\   __  \\|\\  \\|\\   ____\\|\\  \\|\\  \\         |\\   __  \\|\\  \\    /  /|\\   __  \\|\\  \\|\\   ___ \\|\\   __  \\|\\   ___  \\|\\   ____\\|\\  ___ \\    \s
            \\ \\  \\|\\ /\\ \\  \\|\\  \\ \\  \\ \\  \\___|\\ \\  \\/  /|_       \\ \\  \\|\\  \\ \\  \\  /  / | \\  \\|\\  \\ \\  \\ \\  \\_|\\ \\ \\  \\|\\  \\ \\  \\\\ \\  \\ \\  \\___|\\ \\   __/|   \s
             \\ \\   __  \\ \\   _  _\\ \\  \\ \\  \\    \\ \\   ___  \\       \\ \\   __  \\ \\  \\/  / / \\ \\  \\\\\\  \\ \\  \\ \\  \\ \\\\ \\ \\   __  \\ \\  \\\\ \\  \\ \\  \\    \\ \\  \\_|/__ \s
              \\ \\  \\|\\  \\ \\  \\\\  \\\\ \\  \\ \\  \\____\\ \\  \\\\ \\  \\       \\ \\  \\ \\  \\ \\    / /   \\ \\  \\\\\\  \\ \\  \\ \\  \\_\\\\ \\ \\  \\ \\  \\ \\  \\\\ \\  \\ \\  \\____\\ \\  \\_|\\ \\\s
               \\ \\_______\\ \\__\\\\ _\\\\ \\__\\ \\_______\\ \\__\\\\ \\__\\       \\ \\__\\ \\__\\ \\__/ /     \\ \\_______\\ \\__\\ \\_______\\ \\__\\ \\__\\ \\__\\\\ \\__\\ \\_______\\ \\_______\\
                \\|_______|\\|__|\\|__|\\|__|\\|_______|\\|__| \\|__|        \\|__|\\|__|\\|__|/       \\|_______|\\|__|\\|_______|\\|__|\\|__|\\|__| \\|__|\\|_______|\\|_______| 
                                                                                                                  \s
            BY IGALSTUDIOS(TM)\s""");
        }
    }


    //declare the game variables
    private static ElementGlobal[][] GameBoard;
    private static int length;
    private static int difficulty;
    private static int DoubleJumpAmount;
    private static int D_amount;
    private static int ChancePowerUps;
    private static int x_player;
    private static int score;
    private static int MaxScore;
    private static boolean doubleJUMP = false;
    private static int MoveSide=0;
    private static int DifficultyMenu;
    private static boolean exitFlag;
    private static boolean ExitFlagCharCustomization;

    private static int cash;
    private static ElementGlobal PlayerChar;
    private static final String[] slots=new String[9];
    private static final String[] achievementControl=new String[10];
    static String currentInput="0";


    static GameDisplay gameDisplay = new GameDisplay();




    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("sun.java2d.opengl", "true");
        // Create an instance of GameDisplay

        // Redirect System.out to the JTextArea in GameDisplay
        System.setOut(new PrintStream(new CustomOutputStream(gameDisplay), true, StandardCharsets.UTF_8));

        // Run the game logic in a separate thread
        new Thread(() -> {
            runGameLogic(gameDisplay);
        }).start();
    }
        private static void runGameLogic(GameDisplay gameDisplay) {
             int DisplayFontSize=gameDisplay.getFontSize();
             int DisplayFontScale=40;
            System.out.println("calibrating the size of the game font needed. click 1 to see the games logo and adjust it until it will fit the screen.");
                    while(Integer.parseInt(currentInput)!=1) {

                    }
            currentInput="";
            while(currentInput.equals("")) {
                try {
                    Thread.sleep(10);

                } catch (Exception  ignored) {}
                displayLogo(false);
                System.out.println("\n");
                System.out.println("enter 1 to enlarge,enter 2 to make it smaller,enter 3 to save & continue");
                if(currentInput.equals("1")){
                    DisplayFontScale--;
                    gameDisplay.getTextPane().setFont(new Font("Consolas", Font.PLAIN, gameDisplay.getFontSize()/DisplayFontScale)); // Set a monospaced font 35

                } else if (currentInput.equals("2")) {
                    DisplayFontScale++;
                    gameDisplay.getTextPane().setFont(new Font("Consolas", Font.PLAIN, gameDisplay.getFontSize()/DisplayFontScale)); // Set a monospaced font 35

                } else if (currentInput.equals("3")) {
                    break;
                }
                else{
                    System.out.println("illegal input!(should be 1-3)");
                }
                currentInput="";
            }
//            System.setProperty("file.encoding", "UTF-8");
//            try {
//            System.out.println("Default Charset: " + System.getProperty("file.encoding"));
//                System.out.println("╭───");
//
//
//            Thread.sleep(7000);
//        }
//        catch (Exception e){
//
//        }

        gameDisplay.clearScreen();

//        System.out.println();
//        System.out.println("Press 1 to continue");
//        System.out.println();
//        System.out.println("-----------------------");
//        while(Integer.parseInt(currentInput)!=1){
//            try {
//                Thread.sleep(10);
//
//            } catch (Exception  ignored) {}
//            //System.out.println("he");
//        }
//        try {
//            Terminal terminal = TerminalBuilder.builder()
//                    .dumb(true)  // Using dumb terminal to avoid system terminal issues
//                    .system(true)  // This uses the system input (System.in)
//                    .build();
//            waitForEnterKey(terminal);
//        } catch (IOException ignored) {}
//        cls();
        System.out.println("Loading..");



            gameDisplay.clearScreen();
        System.out.println("----------------------------------------------------------------------------");

        //load system Main
        LoadSystem(true);


        System.out.println("----------------------------------------------------------------------------");

                try {
                    Thread.sleep(2000);
                    //700
                } catch (Exception ignored) {
                }
            gameDisplay.clearScreen();
        //display Logo with animation
        sfx("BrickAvoidanceLogoJingle.wav");
        displayLogo(true);
        try {
            Thread.sleep(1200);

        } catch (Exception  ignored) {}


        //update checking

        System.out.println("Game version: "+CURRENT_VERSION);
        System.out.println();


        //try to check for newer version
        HttpClient client = HttpClient.newHttpClient();
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(VERSION_URL)).build();
            HttpResponse<String> response;

            do {
                response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 301 || response.statusCode() == 302) {
                    String newUrl = response.headers().firstValue("Location").orElse(null);
                    if (newUrl == null) throw new IOException("No redirect location found.");
                    request = HttpRequest.newBuilder().uri(URI.create(newUrl)).build();
                }
            } while (response.statusCode() == 301 || response.statusCode() == 302);

            if (response.statusCode() == 200) {
                String latestVersion = response.body().trim();

                if (!latestVersion.equals(CURRENT_VERSION)) {
                    System.out.println("----------------------------------------------------------------------------");
                    System.out.println("Version "+latestVersion+" is available!");
                    sfx("UpdateSound.wav");
                    System.out.println("download the update from the official site of BrickAvoidance(TM):");
                    System.out.println("https://igalstudios.itch.io/brick-avoidance");
                    // Handle update logic here
                } else {
                    System.out.println("----------------------------------------------------------------------------");
                    System.out.println("You are on the latest version ;)");
                    System.out.println("Visit our official itch.io page to discover more of our games!");
                    System.out.println("https://igalstudios.itch.io/");
                }
            } else {
                System.out.println("----------------------------------------------------------------------------");
                System.out.println("Failed to retrieve the version file. HTTP status code: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }


        System.out.println("----------------------------------------------------------------------------");
        System.out.println();
        try {
            Thread.sleep(500);

        } catch (Exception  ignored) {}


        char tutorial;
        System.out.println("first time playing? (Y/N)");
            while(!currentInput.equals("Y") && !currentInput.equals("N")  && !currentInput.equals("y")  && !currentInput.equals("n") ){
                try {
                    Thread.sleep(10);

                } catch (Exception  ignored) {}
            }
            tutorial=currentInput.charAt(0);
            gameDisplay.clearScreen();

        if(tutorial=='Y' || tutorial=='y'){
            sfx("GameTutorialPart1.wav");
            System.out.println("Welcome to BrickAvoidance!");
            System.out.println("Your mission is simple: avoid the falling bricks and survive as long as possible.");
            System.out.println("The falling bricks will look like the # symbol.");
            System.out.println("If one lands on you, it’s game over!");

            System.out.println("You control the player, which looks like the @ symbol.");
            System.out.println("You can move left, right, or diagonally to dodge the falling obstacles.");
            System.out.println("Here’s an example of the player jumping:");
            System.out.println();
            System.out.println("Move left:  @       Move right:       @");
            System.out.println("             @                       @");

            try {
                Thread.sleep(getAudioLength("GameTutorialPart1.wav"));
            } catch (Exception  ignored) {}
            System.out.println();
            System.out.println("-----------------------");
            System.out.println("Press 1 to continue");
            System.out.println("-----------------------");
            Integer.parseInt(getValidatedInput(Integer.toString(1), Integer.toString(1), "illegal input!(should be 1)",true,"number"));
            gameDisplay.clearScreen();


            sfx("GameTutorialPart2.wav");

            System.out.println("Simple, right?");

            System.out.println("Now, there are power-ups to help you out.");
            System.out.println("The 'Double Jump,' which will look like the ^ symbol, lets you jump over walls.");
            System.out.println("The 'Digger,' which will look like the W symbol, allows you to dig through a wall right in front of you.");
            System.out.println("But be careful— you start with only a limited number of these power-ups, so use them wisely.");

            System.out.println("Don’t worry though! More power-ups will appear randomly on the board.");
            System.out.println("Keep an eye out and collect them to stay in the game.");

            System.out.println("Now that you know the basics, you’re ready to play BrickAvoidance!");
            System.out.println("Good luck!");

            try {
                Thread.sleep(getAudioLength("GameTutorialPart2.wav"));
            } catch (Exception  ignored) {}
            System.out.println();
            System.out.println("-----------------------");
            System.out.println("Press 1 to continue");
            System.out.println("-----------------------");
            Integer.parseInt(getValidatedInput(Integer.toString(1), Integer.toString(1), "illegal input!(should be 1)",true,"number"));
            gameDisplay.clearScreen();
            sfx("MenuClick.wav");
        }
        else{
            sfx("MenuClick.wav");
        }

        //Activation of the BrickAvoidance soundtrack:
        setAudio(AllowAudio);

        int menu;
        while(true) {
            exitFlag=false;
            MainMenu:
            while(!exitFlag) {
                gameDisplay.clearScreen();
                displayLogo(false);

                System.out.println();
                //menu
                System.out.println("---------------------------------menu:--------------------------------------");
                System.out.print("(1) to play (last score: " + score + " ,high score: " + MaxScore + ")");
                if (score == MaxScore && score != 0) {
                    System.out.print(" CONGRATS! YOU BROKE THE RECORD! ");
                }
                System.out.println();
                System.out.println("(2) to "+(AllowAudio == 1 ? "mute" : "unmute")+" the audio");
                System.out.println("(3) character customization(current character: "+PlayerChar.getType()+")");
                System.out.println("(4) achievements");
                System.out.println("(5) to exit");
                System.out.println("----------------------------------------------------------------------------");

                //input check
                menu = Integer.parseInt(getValidatedInput(Integer.toString(1), Integer.toString(5), "illegal input!(should be 1-5)",true,"number"));

                // Check the menu selection using switch
                switch (menu) {
                    case 1:
                        MenuOptionDifficulty();
                        break;

                    case 2:
                        // Toggle audio settings
                        AllowAudio = (AllowAudio == 1) ? 0 : 1;
                        setAudio(AllowAudio);

                        // Save the settings to a file
                        modifySaveFile(0,String.valueOf(AllowAudio));
                        break;

                    case 3:

                        CharacterCustomization();

                        break;

                    case 5:
                        // Exit the game
                        System.out.println("Thank you for playing " + System.getProperty("user.name") + "!");
                        try {
                            Thread.sleep(3000);
                        } catch (InterruptedException ignored) {
                        }
                        System.exit(0);
                        break;
                }

            }


            // code for clear console function
            gameDisplay.clearScreen();



            //reset conditions before new game
            score=0;




            //fill the board with space char

            for (int y_place = 0; y_place < length; y_place++) {
                for (int x_place = 0; x_place < length; x_place++) {
                    GameBoard[y_place][x_place] = new ElementGlobal(' ');
                }
            }



            //make the player a little closer to the start of the elements
            for(int i=0;i<length-1;i++){
                GameBoardManagmentBeforeGameStarts();//
                generateBoardElements();
            }


            for (int i = 0; i < length; i++) {
                //System.out.println(i);
                // Assign the letter to the game board
                GameBoard[length - 1][i] = new ElementGlobal((char) ('A' + i-1));
            }

            //enlarge game font for clarity
            gameDisplay.getTextPane().setFont(new Font("Consolas", Font.PLAIN, gameDisplay.getFontSize()/(DisplayFontScale-DisplayFontScale*18/100))); // Set a monospaced font 35


            printGameBoardOld();
            printStats();

            //calculate the middle of the board & place there the player
            System.out.println("where to put the player?(A-" + (char)('A' + length - 2) + ")");
            for(int i=0;i<length;i++){
                GameBoard[length-1][i]=new ElementGlobal(' ');
            }
            x_player = getValidatedInput(
                    String.valueOf('A'),
                    String.valueOf((char)('A' + length - 2)),
                    "Illegal input!(should be A-" + (char)('A' + length - 2) + ")",
                    true,
                    "letter"
            ).charAt(0) - 'A'+1;
            GameBoard[length - 1][x_player] = new ElementGlobal(PlayerChar.getType());



            GameLoop:
            while (true) {
                // Clear console and print game board
                gameDisplay.replaceScreenWith(printGameBoard());


                printStats();

                // Generate random bricks and power-ups
                generateBoardElements();

                // Player controls & input validation
                if (MoveSide != 4) {
                    System.out.println("controls: (1) left , (2) right , (3) straight , (4) use 'double jump'[^] ,(5) use 'digger'[W] ,(9) exit");
                    verifyPlayerMovementChoiceToMoveSide();
                }

                // Handle player movement and actions
                switch (MoveSide) {
                    case 1:
                        movePlayerLeft();
                        break;

                    case 2:
                        movePlayerRight();
                        break;

                    case 4:
                        handleDoubleJump();  // Execute double jump logic
                        break;

                    case 5:
                        useDigger();  // Execute digger logic
                        break;

                    case 9:
                        sfx("MenuClick.wav");
                        calculateAndSaveScore();
                        gameDisplay.getTextPane().setFont(new Font("Consolas", Font.PLAIN, gameDisplay.getFontSize()/DisplayFontScale));
                        break GameLoop;  // Exit the game loop
                }



                // Play jump sound
                sfx(PickRandomSfxForJump());

                // Define the action map for different types of elements
                Map<Character, Runnable> actionMap = new HashMap<>();

                // Iterate over the game board
                for (int y_move = length - 1; y_move >= 0; y_move--) {
                    for (int x_move = 0; x_move < length; x_move++) {
                        ElementGlobal current = GameBoard[y_move][x_move];
                        ElementGlobal below = (y_move < length - 1) ? GameBoard[y_move + 1][x_move] : null;
                        char currentType = current.getType();

                        // Game over check
                        if (currentType == '#' && below != null && below.getType() == PlayerChar.getType()) {
                            calculateAndSaveScore();
                            gameOver();
                            gameDisplay.getTextPane().setFont(new Font("Consolas", Font.PLAIN, gameDisplay.getFontSize()/DisplayFontScale));
                            break GameLoop;
                        }

                        // Handle power-up collection
                        if (below != null && below.getType() == PlayerChar.getType()) {
                            if (currentType == '^') {
                                DoubleJumpAmount++;
                                sfx("PowerupCollecting.wav");
                                GameBoard[y_move][x_move]=new ElementGlobal(' ');//remove from the board the collected power-up
                            } else if (currentType == 'W') {
                                D_amount++;
                                sfx("PowerupCollecting.wav");
                                GameBoard[y_move][x_move]=new ElementGlobal(' ');//remove from the board the collected power-up
                            }
                        }

                        // Define the move actions
                        Runnable moveAction = getRunnable(y_move, x_move, currentType);

                        // Register actions in the map for falling elements
                        if (currentType == '#' || currentType == '^' || currentType == 'W') {
                            actionMap.put(currentType, moveAction);
                        }

                        // Execute the move action if it exists
                        if (actionMap.containsKey(currentType) && y_move < length - 1) {
                            actionMap.get(currentType).run();
                        }

                        // Handle elements reaching the bottom of the board (don't remove the player '@')
                        if (y_move == length - 1 && currentType != ' ' && currentType != PlayerChar.getType()) {
                            GameBoard[y_move][x_move] = new ElementGlobal(' ');
                        }
                    }
                }

                // Calculate score
                score++;
                if (DifficultyMenu != 4) {
                    if (score > MaxScore) {
                        MaxScore = score;
                    }
                }

            }
        }




    }


    private static void CharacterCustomization() {
        while (true) {
            gameDisplay.clearScreen();
            displayLogo(false);
            System.out.println();
            System.out.println("----------------------------------------------------------------------------");

            String[] topLine =    new String[9];
            String[] middleLine = new String[9];
            String[] bottomLine = new String[9];
            for (int i = 0; i < 9; i++) {
                if (slots[i] == null) {
                    topLine[i] =    "╭───╮";
                    middleLine[i] = "│ ╳ │";
                    bottomLine[i] = "╰───╯";
                } else {
                    if (PlayerChar.getType() == slots[i].charAt(0)) {
                        topLine[i] =    "╭───╮";
                        middleLine[i] = "│ " + slots[i].charAt(0) + " │";
                        bottomLine[i] = "╰─^─╯";
                    } else {
                        topLine[i] =    "╭───╮";
                        middleLine[i] = "│ " + slots[i].charAt(0) + " │";
                        bottomLine[i] = "╰───╯";
                    }
                }
            }
            System.out.println(String.join("", topLine));
            System.out.println(String.join("", middleLine));
            System.out.println(String.join("", bottomLine));
            System.out.println("  1    2    3    4    5    6    7    8    9");


            System.out.println("----------------------------------------------------------------------------");
            System.out.println("choose character slot to configure(1-9) or enter 0 to exit");
            System.out.println("----------------------------------------------------------------------------");
            int SlotDecision = Integer.parseInt(
                    getValidatedInput(
                            "0",            // Minimum input value as String
                            "9",            // Maximum input value as String
                            "Illegal input! (should be 1-9)", // Error message
                            true,           // DoSfx (true or false)
                            "number"        // Input type
                    )
            );
            if (SlotDecision == 0) {
                ExitFlagCharCustomization = true;
                break;
            } else {
                while (true) {
                    System.out.println("----------------------------------------------------------------------------");
                    int min;
                    int max;
                    if (slots[SlotDecision - 1] == null) {
                        min = 1;
                        max=2;
                        System.out.println("this slot is locked thus cannot be edited, you can buy it using option (2)");
                        System.out.println("(1) buy slot");
                        System.out.println("(2) back");

                    } else {
                        min = 1;
                        max=3;
                        System.out.println("(1) choose this slot to serve as your character");
                        System.out.println("(2) edit slot");
                        System.out.println("(3) back");
                    }

                    System.out.println("----------------------------------------------------------------------------");


                    int decision = Integer.parseInt(getValidatedInput(String.valueOf(min), String.valueOf(max), "Illegal input! (should be " + min + "-" + max + ")", true, "number"));
                    if(max==2) {
                        decision++;
                    }
                    if (decision == 1) {
                        modifySaveFile(4, String.valueOf(slots[SlotDecision - 1].charAt(0)));

                        break;
                    } else if (decision == 2) {

                        System.out.println("what char would you like to use?");
                        currentInput="";
                        while(currentInput.equals("")){
                            try {
                                Thread.sleep(10);

                            } catch (Exception  ignored) {}
                        }
                        char CharDecision = currentInput.charAt(0);
                        modifySaveFile(SlotDecision + 4, String.valueOf(CharDecision));
                        //set as the default game player
                        modifySaveFile(4, String.valueOf(CharDecision));
                        break;
                    } else if (decision == 3) {
                        break;
                    }
                }

            }


        }
    }

    private static void MenuOptionDifficulty(){
        // Code for clear console function and difficulty selection
        gameDisplay.clearScreen();
        displayLogo(false);
        System.out.println();

        System.out.println("-----------------------------choose difficulty:-----------------------------");
        System.out.println("(1) EasyMode(TM) for novice players");
        System.out.println("(2) the classic BrickAvoidance(TM) experience");
        System.out.println("(3) UltraAvoidance+(TM) if the classic experience is not enough");
        System.out.println("(4) customized(for advanced players)");
        System.out.println("(5) back");
        System.out.println("----------------------------------------------------------------------------");

        // Input check
        int DifficultyMenu = Integer.parseInt(getValidatedInput(String.valueOf(1), String.valueOf(5), "Illegal input! (should be 1-5)", true, "number"));

        // Set difficulty based on user choice
        switch (DifficultyMenu) {
            case 1:
                length = 7;
                GameBoard = new ElementGlobal[length][length];
                difficulty = 3;
                DoubleJumpAmount = 5;
                D_amount = 5;
                ChancePowerUps = 3;
                exitFlag=true;
                break ;

            case 2:
                length = 10;
                GameBoard = new ElementGlobal[length][length];
                difficulty = 6;
                DoubleJumpAmount = 1;
                D_amount = 1;
                ChancePowerUps = 10;
                exitFlag=true;
                break ;

            case 3:
                length = 20;
                GameBoard = new ElementGlobal[length][length];
                difficulty = 15;
                DoubleJumpAmount = 1;
                D_amount = 0;
                ChancePowerUps = 20;
                exitFlag=true;
                break;

            case 4:
                System.out.println("*NOTE* score saving is disabled in `customized`!");

                // Ask length & set the board size
                System.out.println("What size of the board do you want?");
                length = Integer.parseInt(getValidatedInput(String.valueOf(2), String.valueOf(1000), "Illegal input! (should be 2-1000)", true, "number")) + 1;                GameBoard = new ElementGlobal[length][length];

                // Set custom difficulty and power-up settings
                System.out.println("What difficulty do you want?");
                difficulty = Integer.parseInt(getValidatedInput(String.valueOf(1), String.valueOf(length), "Illegal input! (should be 1 <--> " + length + ")", true, "number"));

                System.out.println("What generating chance of power-ups do you want?");
                ChancePowerUps = Integer.parseInt(getValidatedInput(String.valueOf(1), String.valueOf(9999999), "Illegal input! (should be 1-9999999)", true, "number"));

                System.out.println("With how many double jumps do you want to start?");
                DoubleJumpAmount = Integer.parseInt(getValidatedInput(String.valueOf(1), String.valueOf(9999999), "Illegal input! (should be 1-9999999)", true, "number"));

                System.out.println("With how many diggers do you want to start?");
                D_amount = Integer.parseInt(getValidatedInput(String.valueOf(1), String.valueOf(9999999), "Illegal input! (should be 1-9999999)", true, "number"));

                exitFlag=true;
                break;
            case 5:
                break;
        }
    }

    private static void GameBoardManagmentBeforeGameStarts(){
        //this is a cut down version of the main gameManagement in the Game loop ,this is used to make the elements closer to the player at the start of a new game
        // Define the action map for different types of elements
        Map<Character, Runnable> actionMap = new HashMap<>();

        // Iterate over the game board
        for (int y_move = length - 1; y_move >= 0; y_move--) {
            for (int x_move = 0; x_move < length; x_move++) {
                ElementGlobal current = GameBoard[y_move][x_move];
                ElementGlobal below = (y_move < length - 1) ? GameBoard[y_move + 1][x_move] : null;
                char currentType = current.getType();

                // Define the move actions
                Runnable moveAction = getRunnable(y_move, x_move, currentType);

                // Register actions in the map for falling elements
                if (currentType == '#' || currentType == '^' || currentType == 'W') {
                    actionMap.put(currentType, moveAction);
                }

                // Execute the move action if it exists
                if (actionMap.containsKey(currentType) && y_move < length - 1) {
                    actionMap.get(currentType).run();
                }

                // Handle elements reaching the bottom of the board (don't remove the player '@')
                if (y_move == length - 1 && currentType != ' ' && currentType != PlayerChar.getType()) {
                    GameBoard[y_move][x_move] = new ElementGlobal(' ');
                }
            }
        }
    }

    private static Runnable getRunnable(int y_move, int x_move, char currentType) {
        return () -> {
            // Ensure falling elements don't overwrite the player '@'
            if (GameBoard[y_move + 1][x_move].getType() != PlayerChar.getType()) {
                GameBoard[y_move][x_move] = new ElementGlobal(' ');
                GameBoard[y_move + 1][x_move] = new ElementGlobal(currentType);
            }
        };
    }

    private static void verifyPlayerMovementChoiceToMoveSide(){
        while (true) {
            MoveSide = Integer.parseInt(getValidatedInput(String.valueOf(1), String.valueOf(9), "Illegal input! (should be 1-9)", false, "number"));
            if (MoveSide < 9 && MoveSide > 5) {
                System.out.println("illegal input!(should be 1-5 or 9)");
            }
            if (MoveSide == 4 && DoubleJumpAmount == 0) {
                sfx("ErrorSound.wav");
                System.out.println("you don't have any double jumps to use, you can get more by finding them on the board (they look like this: ^)");
            } else if (MoveSide == 5 && D_amount == 0) {
                sfx("ErrorSound.wav");
                System.out.println("you don't have any diggers to use, you can get more by finding them on the board (they look like this: W)");
            } else {
                break;
            }
        }
    }
    private static void handleDoubleJump() {
        if (!doubleJUMP) {
            DoubleJumpAmount--;
            sfx("DoubleJumpUse.wav");
            doubleJUMP = true;  // First jump executed
            GameBoard[length - 1][x_player] = new ElementGlobal(' ');
        } else {
            // Complete the double jump
            System.out.println("Double jump is in progress!");
            GameBoard[length - 1][x_player] = new ElementGlobal(PlayerChar.getType());
            doubleJUMP = false;
            MoveSide =0;
        }
    }

    private static void movePlayerLeft() {
        System.out.println(x_player);
        if (x_player - 1 > 0) {
            GameBoard[length - 1][x_player] = new ElementGlobal(' ');
            x_player--;
            GameBoard[length - 1][x_player] = new ElementGlobal(PlayerChar.getType());
        }
    }

    private static void movePlayerRight() {
        if (x_player + 1 < length) {
            GameBoard[length - 1][x_player] = new ElementGlobal(' ');
            x_player++;
            GameBoard[length - 1][x_player] = new ElementGlobal(PlayerChar.getType());
        }
    }

    private static void useDigger() {
        if (D_amount > 0) {
            D_amount--;
            sfx("DiggerUse.wav");
            GameBoard[length - 2][x_player] = new ElementGlobal(' ');
        }
    }

    private static String printGameBoard() {
        StringBuilder boardOutput = new StringBuilder(); // Create a StringBuilder to store the output

        for (int y_print = 1; y_print < length; y_print++) {
            boardOutput.append("|"); // Append the opening border
            for (int x_place = 1; x_place < length; x_place++) {
                boardOutput.append(GameBoard[y_print][x_place].getType()); // Append the cell type
            }
            boardOutput.append("|").append("\n"); // Append the closing border and newline
        }

        return boardOutput.toString(); // Return the accumulated output as a string
    }
    private static void printGameBoardOld(){
        for (int y_print = 1; y_print < length; y_print++) {
            System.out.print("|");
            for (int x_place = 1; x_place < length; x_place++) {
                System.out.print(GameBoard[y_print][x_place].getType());
            }
            System.out.println("|");
        }

    }
    private static void gameOver(){
        sfx("Game_Over.wav");
        System.out.println(" ");
        System.out.println("-------------");
        System.out.println("-=GAME OVER=-");
        System.out.println("-------------");
        System.out.println(" ");
        System.out.println("Enter 9 to return to the main menu");
        getValidatedInput("9", "9", "Illegal input! (should be 9)", true, "number");
    }

    private static void calculateAndSaveScore() {
        if (DifficultyMenu != 4) {
            modifySaveFile(1,String.valueOf(score));
            modifySaveFile(2,String.valueOf(MaxScore));
        }
    }

    private static void generateBoardElements() {
        // Generate random bricks
        int random_x;
        for (int dfclty = 0; dfclty < difficulty; dfclty++) {
            random_x = (int) (Math.random() * length);
            GameBoard[0][random_x] = new ElementGlobal('#');
        }

        // Generate random power-ups
        random_x = (int) (Math.random() * (ChancePowerUps + 1));
        if (random_x == 0) {
            random_x = (int) (Math.random() * 2);
            char powerUpType = (random_x == 0) ? '^' : 'W';
            random_x = (int) (Math.random() * length);
            GameBoard[0][random_x] = new ElementGlobal(powerUpType);
        }
    }

    private static void printStats() {
        for (int i = 0; i < length + 1; i++) {
            System.out.print("~");
        }
        System.out.println("~");
        System.out.println("score: " + score);
        System.out.print("[^]:" + DoubleJumpAmount);
        System.out.println(" [W]:" + D_amount);
        for (int i = 0; i < length + 1; i++) {
            System.out.print("~");
        }
        System.out.println("~");
    }

    private static String PickRandomSfxForJump(){
        String RandomjsfxString = null;
        Random random=new Random();
        switch (random.nextInt(4)+1) {
            case 1 -> RandomjsfxString = "jump_1.wav";
            case 2 -> RandomjsfxString = "jump_2.wav";
            case 3 -> RandomjsfxString = "jump_3.wav";
            case 4 -> RandomjsfxString = "jump_4.wav";
        }
        return RandomjsfxString;
    }


    private static void sfx(String type) {
        if (AllowAudio == 1) {
            try {
                // Load the audio resource as a stream
                InputStream audioStream = new BufferedInputStream(
                        Objects.requireNonNull(Main.class.getClassLoader().getResourceAsStream(type))
                );
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioStream);

                // Create a new Clip for each sound play
                Clip clip = AudioSystem.getClip();
                clip.open(audioInputStream);

                // Add a listener to close the clip when it finishes playing
//                clip.addLineListener(event -> {
//                    if (LineEvent.Type.STOP.equals(event.getType())) {
//                        clip.close();
//                    }
//                });

                // Start playing the clip
                clip.start();

            } catch (Exception ignored) {
                // Log exception if needed for debugging
            }
        }
    }

    public static void cls() // code for clear console function
    {
        try
        {
            new ProcessBuilder("cmd","/c","cls").inheritIO().start().waitFor();
        }catch(Exception E)
        {
            System.out.println("error while trying to clean the cmd: "+E);
        }
    }
    public static void delay(long milliseconds) {
        try {
            // Create a new thread for the delay to avoid blocking the UI
            Thread thread = new Thread(() -> {
                try {
                    Thread.sleep(milliseconds); // Sleep for the specified duration
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // Restore interrupted status
                }
            });
            thread.start(); // Start the delay thread
            thread.join(); // Wait for the delay to complete
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore interrupted status
        }
    }
}
