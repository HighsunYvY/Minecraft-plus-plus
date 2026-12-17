package dev.mcplusplus.copper;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CopperRulesTest {
    @Test void rainAndWater() {
        int p=0;
        for(int i=0;i<299;i++) p=CopperRules.advance(p,0,2,0);
        assertEquals(598,p);
        assertEquals(600,CopperRules.advance(p,0,2,0));
        assertEquals(603,CopperRules.advance(p,0,2,5));
        assertEquals(598,CopperRules.advance(p,0,0,0));
        assertEquals(1800,CopperRules.advance(1798,0,2,5));
    }
    @Test void waxAndScraping() {
        assertEquals(598,CopperRules.advance(598,1,2,5));
        assertEquals(1200,CopperRules.scrape(1800));
        assertEquals(600,CopperRules.scrape(1799));
        assertEquals(0,CopperRules.scrape(601));
        assertEquals(0,CopperRules.scrape(0));
    }
    @Test void damageFollowsActualDurability() {
        assertEquals(0,CopperRules.wear(0,60,()->0));
        assertEquals(4,CopperRules.wear(2,60,()->.59));
        assertEquals(2,CopperRules.wear(2,60,()->.6));
        assertEquals(1,CopperRules.wear(1,0,()->0));
        assertEquals(-2,CopperRules.wear(-2,60,()->0));
    }
    @Test void pulsesAtEndOfEachTwoSeconds() {
        for(int n=1;n<=3;n++) {
            int count=0;
            for(int i=40*n;i>0;i--) if(CopperRules.pulse(i)) count++;
            assertEquals(n,count);
        }
        assertTrue(CopperRules.pulse(1));
        assertFalse(CopperRules.pulse(40));
    }
}
