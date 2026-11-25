package ch.heigvd;

public class Operations {
    private double total = 0.0;

    public double getTotal(){
        return total;
    }

    public double add(double x){
        total += x;
        return total;
    }

    public double sub(double x){
        total -= x;
        return total;
    }

    public double mult(double x){
        total *= x;
        return total;
    }

    public double div(double x){
        if(x == 0.0){
            return total;
        }else{
            total /= x;
            return total;
        }
    }

    public double sqr(){
        total *= total;
        return total;
    }

    public double srt(){
        if(total < 0.0){
            return 0.0;
        }else{
            total = Math.sqrt(total);
            return total;
        }
    }

    public double mem(){
        total = 0.0;
        return total;
    }
}
