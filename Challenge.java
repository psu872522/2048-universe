/** 유효한 이동만 차감한다. CLASSIC의 -1은 무제한을 의미한다. */
public class Challenge {
    public static final String[] NAMES= {
        "CLASSIC","EASY","NORMAL","HARD"
    };
    public static final int[] LIMITS= {
        -1,200,100,50
    };
    private int mode=0, remaining=-1;
    public void start(int mode) {
        restore(mode,LIMITS[mode]);
    }
    public void restore(int mode,int remaining) {
        if(mode<0||mode>=LIMITS.length)throw new IllegalArgumentException("Invalid challenge mode");
        if(mode==0) {
            if(remaining!=-1)throw new IllegalArgumentException("Invalid classic state");
        } else if(remaining<0||remaining>LIMITS[mode])throw new IllegalArgumentException("Invalid challenge state");
        this.mode=mode;
        this.remaining=remaining;
    }
    public void moved(boolean changed) {
        if(changed&&remaining>0)remaining--;
    }
    public boolean exhausted() {
        return remaining==0;
    }
    public int mode() {
        return mode;
    }
    public int remaining() {
        return remaining;
    }
}
