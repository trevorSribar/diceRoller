public class DiceRoller {
    public static void main(String args[]){
        DiceRoller runner = new DiceRoller();
        runner.setAdvantage();
        runner.setNumDice(3);
        runner.setNumDropped(1);
        runner.setNumSides(6);
        runner.createMassFunction();
        runner.createPMF();
        runner.createPossibleRolls();
        //runner.printPossibleRolls();
        //runner.printMassFunctionAsArray();
        //runner.printNumTotalRolesAndExpected();
        //runner.printPMF();
        //runner.printMassFunctionAsGraph();
        runner.printAllInRows();

    }
    /*Goals
     Create Mass Function array for any number of "s" sided dice dropping "d" lowest OR highest rolls  
     Create array of possible rolls
     Create PMF (array of probability for each possible roll)
     Print array of probability percentages that is exactly 3 decimals, with values >0.001 being written as >0.001
     */
    double[] PMF;
    int[] massFunction;
    int[] possibleRolls;
    int numDice = 1;
    int numSides = 6;
    int numDroppedDice = 0;
    boolean advantage = true;

    //setters
    void setNumDice(int wantedDice){
        numDice = wantedDice;
    }
    void setNumSides(int wantedNumberOfSides){
        numSides = wantedNumberOfSides;
    }
    void setNumDropped(int wantedNumberOfDroppedDice){
        numDroppedDice = wantedNumberOfDroppedDice;
    }
    void setAdvantage(){
        advantage = true;
    }
    void setDisadvantage(){
        advantage=false;
    }

    //getters
    double[] getPMF(){
        return PMF;
    }
    int[] getMassFunction(){
        return massFunction;
    }
    int[] getPossibleRolls(){
        return possibleRolls;
    }

    //Printers
    void printPMF(){
        System.out.println("PMF: ");
        for(int i = 0; i<PMF.length;i++){
            System.out.print(toThreeDigitString(PMF[i])+"\t");
        }
        System.out.println("\n");
    }
    void printPMFRaw(){
        System.out.println("Raw PMF:");
        for(int i = 0; i<PMF.length;i++){
            System.out.println(PMF[i]);
        }
        System.out.println("\n");
    }
    void printMassFunctionAsArray(){
        System.out.println("Mass Function:");
        for(int i = 0; i<massFunction.length;i++){
            System.out.print(massFunction[i]+"\t");
        }
        System.out.println("\n");
    }
    void printMassFunctionAsGraph(){//might want to make this for .txts
        int median = 0;
        for(int i = 0; i<massFunction.length;i++){
            if(massFunction[i]>median){
                median=massFunction[i];
            }
        }
        for(int row = (median/2+median%2); row>0;row--){
            for(int i = 0; i<massFunction.length;i++){
                if(massFunction[i]>row*2-2){
                    if(massFunction[i]-((row*2)-2)==1){
                        System.out.print("/");
                    }
                    else{
                        System.out.print("x");
                    }
                }
                else{
                    System.out.print(" ");
                }
                System.out.print(" ");
            }
            System.out.print("\n");
        }
        System.out.println("\n");
    }
    void printPossibleRolls(){
        System.out.println("Possible Rolls: ");
        for(int i = 0; i<possibleRolls.length;i++){
            System.out.print(possibleRolls[i]+"\t");
        }
        System.out.println("\n");
    }
    void printArray(int[] arr){
      for(int i = 0; i<arr.length;i++){
          System.out.print(arr[i]+"\t");
      }
      System.out.print("\n");
  }
    void printNumTotalRolesAndExpected(){
        long total = 0;
        for(int i = 0; i<massFunction.length;i++){
            total+=(long)massFunction[i];
        }
        System.out.println(total+"/"+powerOf(numSides, numDice)+" Expected Dice Rolls");
    }
    void printAllInRows(){
        System.out.println("Number\tProbability\tTimes Rolled");
        for(int i = 0; i<PMF.length;i++){
            System.out.println(possibleRolls[i]+"\t"+toThreeDigitString(PMF[i])+"\t\t"+massFunction[i]);
        }
        System.out.print("\n");
    }

    //the math
    void createPMF(){
        long totalNumRoles = powerOf(numSides, numDice);
        if(totalNumRoles==-1){
            System.out.println("fatal powerOf error occured");
            return;
        }
        int minVal = numDice-numDroppedDice;
        int maxVal = (numDice-numDroppedDice)*numSides;
        PMF = new double[maxVal-minVal+1];
        for(int i = 0; i<=maxVal-minVal; i++){
            PMF[i]=(double)massFunction[i]/(double)totalNumRoles;
        }
    }
    void createMassFunction(){
        int[] diceRolledNumbers = generateArrayForRolling();
        int minVal = numDice-numDroppedDice;
        int maxVal = (numDice-numDroppedDice)*numSides;
        massFunction = new int[maxVal-minVal+1];
        int[] maxRolledVal = new int[numDice];
        for(int i = 0; i < numDice; i++){
            maxRolledVal[i] = numSides;
        }
        int numCycles = 0; //this is just to make sure the program is running
        int cyclesInHunderedMil = 0;
        while(!checkArraysDifferent(maxRolledVal,diceRolledNumbers)){
            numCycles++;
            if(numCycles%100000000 == 0){
                cyclesInHunderedMil++;
                System.out.println("cycle completed: "+cyclesInHunderedMil);
            }

            diceRolledNumbers = incrementRolledDiceNumber(diceRolledNumbers);
            int[] diceRolledNumbersToDrop = new int[numDice];
            for(int j = 0; j<numDice;j++){
                diceRolledNumbersToDrop[j]=diceRolledNumbers[j];
            }
            diceRolledNumbersToDrop = removeDropped(diceRolledNumbersToDrop);
            massFunction[valOfRoll(diceRolledNumbersToDrop)-minVal]++;
        }
    }
    void createPossibleRolls(){
        int minVal = numDice-numDroppedDice;
        int maxVal = (numDice-numDroppedDice)*numSides;
        possibleRolls = new int[maxVal-minVal+1];
        for(int i = 0; i<=maxVal-minVal;i++){
            possibleRolls[i]=i+minVal;
        }
    }

    //helpers
    long powerOf(int base, int power){
        if(power==0){
            return 1;
        }
        long returned = base;
        for(int i = 1; i<power;i++){
            long previous = returned;
            returned*=(long)base;
            if(previous>returned){
                System.out.println("FATAL ERROR: POWER LARGER THAN 2^32");//only 2^32 cuase longs are signed
                return -1;
            }
        }
        return returned;
    }
    int[] generateArrayForRolling(){
        int[] diceRolledNumbers = new int[numDice];
        for(int i = 1; i<numDice; i++){//we ignore the 1st dice because we start by incrementing it
            diceRolledNumbers[i]=1;
        }
        return diceRolledNumbers;
    }
    int[] incrementRolledDiceNumber(int[] diceRolledNumbers){
        diceRolledNumbers[0]++;
        if(diceRolledNumbers[0]>numSides){//if we went over the maximum allowed roll
            diceRolledNumbers[0]=1;
            for(int j = 1; j<numDice;j++){//ripple add the remaining dice, end if we stop adding
                diceRolledNumbers[j]++;
                if(diceRolledNumbers[j]>numSides){
                    diceRolledNumbers[j]=1;
                }
                else{
                    j=numDice;
                }
            }
        }
        return diceRolledNumbers;
    }
    int[] removeDropped(int[] diceRolledNumbers){
        for(int i = 0; i<numDroppedDice;i++){
            int smallest = numSides+1; // replace "smallest" with "largest" when advantage = FALSE
            int smallestIndex = 0;
            for(int dice = 0; dice<numDice;dice++){
                if(advantage){
                    if(diceRolledNumbers[dice]!=0 && diceRolledNumbers[dice]<smallest){
                        smallest=diceRolledNumbers[dice];
                        smallestIndex=dice;
                    }
                }
                else{
                    if(diceRolledNumbers[dice]!=0 && diceRolledNumbers[dice]>smallest){
                        smallest=diceRolledNumbers[dice];
                        smallestIndex=dice;
                    }
                }
            }
            diceRolledNumbers[smallestIndex]=0;
        }
        return diceRolledNumbers;
    }
    int valOfRoll(int[] diceRolledNumbers){
        int total = 0;
        for(int i = 0; i<numDice; i++){
            total+=diceRolledNumbers[i];
        }
        return total;
    }
    String toThreeDigitString(double decimal){
        decimal*=100;
        if(decimal<0.001){
            return "<0.001";
        }
        String returned = Double.toString(decimal);
        int decimalLocation = returned.indexOf(".");
        if(decimalLocation==-1||returned.length()<decimalLocation+4){
            return returned;
        }
        returned = returned.substring(0, decimalLocation+5);
        if(returned.charAt(decimalLocation+4)>=53){
            int numAtThousanths = returned.charAt(decimalLocation+4);
            numAtThousanths++;
            returned = returned.substring(0, decimalLocation+3)+(char)numAtThousanths;
        }
        else{
            returned = returned.substring(0, decimalLocation+4);
        }
        return returned;
    }
    boolean checkArraysDifferent(int[] arr1, int[] arr2){
        for(int i = 0; i<arr1.length;i++){
            if(arr1[i]!=arr2[i]){
                return false;
            }
        }
        return true;
    }
}

