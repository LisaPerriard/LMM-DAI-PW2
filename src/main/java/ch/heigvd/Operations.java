package ch.heigvd;

import java.util.HashMap;
import java.util.Map;

public class Operations {
    private double total = 0.0;
    private Map<Integer,Double> memory = new HashMap<>();

    public double getTotal(){
        return total;
    }

    public void add(double x){
        total += x;
    }

    public void sub(double x){
        total -= x;
    }

    public void mult(double x){
        total *= x;
    }

    public boolean div(double x){
        if(x == 0.0){
            return false;
        }else{
            total /= x;
            return true;
        }
    }

    public void sqr(){
        total *= total;
    }

    public boolean srt(){
        if(total < 0.0){
            return false;
        }else{
            total = Math.sqrt(total);
            return true;
        }
    }

    public void setMem(int slot){
        memory.put(slot, total);
    }

    /**
     * Returns the value stored at the memory slot {@code slot}
     * @param slot The number of the memory slot.
     * @return The value at the memory slot {@code slot}.
     *          Returns null is the slot is empty.
     */
    public Double getMem(int slot){
        return memory.get(slot);
    }

    public void cncl() {
        total = 0.0;
    }

    public void rst() {
        total = 0.0;
        memory.clear();
    }
}
