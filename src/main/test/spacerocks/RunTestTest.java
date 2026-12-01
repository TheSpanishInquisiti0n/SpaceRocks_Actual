package spacerocks;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

public class RunTestTest{
    @Test
    void launcherCanBeCreated(){
        assertNotNull(new RunTest());
    }
}
