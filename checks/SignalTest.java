package dev.waitless;
import static dev.waitless.Signal.Result.*;

public class SignalTest {
    public static void main(String[] args) {
        String url = "Join https://meet.google.com/abc-defg-hij";
        check("chat","Sam","sending soon","",WAIT);
        check("chat","Sam",url,"",CANDIDATE);
        check("other","Sam",url,"",WAIT);
        check("chat","Sam",url.replace(".com",".com.fake"),"",WAIT);
        check("chat","Sam",url,"ticket",WAIT);
        check("chat","Sam","Ticket ready","TICKET",CANDIDATE);
        check("chat","other",url,"",WAIT);
        if (Signal.check(10,10,"chat","","","chat","Sam",url)!=EXPIRED)
            throw new AssertionError("Deadline wins");
        check("chat","Sam","Your order is ready","order | ready | !not",CANDIDATE);
        check("chat","Sam","Order not ready","order | ready | !not",WAIT);
        check("chat","Sam","Order packed","order | ready",WAIT);
        check("chat","Sam","Order packed","!ready",WAIT);
        check("chat","Sam","Order packed","order | ",WAIT);
        System.out.println("13 checks passed");
    }
    static void check(String app,String title,String text,String phrase,Signal.Result expected) {
        if (Signal.check(1,10,"chat","Sam",phrase,app,title,text)!=expected)
            throw new AssertionError(text);
    }
}
