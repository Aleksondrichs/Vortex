package dev.vortex;

final class Wear {
    static int percent(int left,int max){
        if(max<=0||left<=0)return 0;
        if(left>=max)return 100;
        return Math.max(1,(int)(100L*left/max));
    }
}
