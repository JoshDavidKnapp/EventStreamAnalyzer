package eventstream;

public class EventStreamAnalyzer{

    public static void main(String[] args){
        System.out.println("Hello from EventStreamAnalyzer!");
        System.out.println("You passed " + args.length + " arguments:");
        for (String arg : args){
            System.out.println(" " + arg);
        }
    }
}