import java.math.BigInteger;
public class GoodDiceRoller {
    public static void main(String args[]){
        GoodDiceRoller runner = new GoodDiceRoller();
        runner.setAdvantage();
        runner.setNumDice(20);
        runner.setNumDropped(19);
        runner.setNumSides(20);
        runner.createMassFunction();
        runner.createPMF();
        runner.createPossibleRolls();
        //runner.printPossibleRolls();
        //runner.printMassFunctionAsArray();
        //runner.printNumTotalRolesAndExpected();
        //runner.printPMF();
        //runner.printPMFRaw();
        //runner.printMassFunctionAsGraph();
        runner.printAllInRows();
        BigInteger total = BigInteger.ZERO;
        for(int i = 0;i<runner.massFunction.length;i++){
            total = total.add(runner.massFunction[i]);
        }
        System.out.println(total+ " total rolls compared to expected: "+ runner.powerOf(runner.numSides, runner.numDice) + "  (diff of " + runner.powerOf(runner.numSides, runner.numDice).subtract(total)+")");
    }
    double[] PMF;
    BigInteger[] massFunction;
    int[] possibleRolls;
    BigInteger[] factorialTable = {BigInteger.ZERO,BigInteger.ONE};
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
    BigInteger[] getMassFunction(){
        return massFunction;
    }
    int[] getPossibleRolls(){
        return possibleRolls;
    }

    //mathers
    void createPossibleRolls(){
        int minRoll = numDice - numDroppedDice;
        int maxRoll = minRoll*numSides;
        int numPossibleRolls = maxRoll-minRoll;
        possibleRolls = new int[numPossibleRolls+1];
        for(int i = 0; i<=numPossibleRolls;i++){
            possibleRolls[i]=minRoll+i;
        }
    }
    void createMassFunction(){
        int numKeptDice = numDice-numDroppedDice;
        int minPossibleRoll = numKeptDice;
        int maxPossibleRoll = numKeptDice * numSides;
        massFunction = getInitializedBigIntArray(maxPossibleRoll-minPossibleRoll+1);
        int[] rolledNum = createFirstRoll(numKeptDice,1);
        int sumRolledNum = 0;
        BigInteger numPossibleRolls = choose(numKeptDice+numSides-1, numSides-1);
        BigInteger printPercentThreshold = new BigInteger("1048576");
        double percentPerThreshold = 100*divideTwoBigInt(printPercentThreshold, numPossibleRolls);
        double currentPercentage = 0;
        for(BigInteger i = BigInteger.ZERO; i.compareTo(numPossibleRolls)!=0; i=i.add(BigInteger.ONE)){
            if(i.add(BigInteger.ONE).mod(printPercentThreshold)==BigInteger.ZERO){
                currentPercentage+=percentPerThreshold;
                printPercentThreshold=printPercentThreshold.multiply(new BigInteger("3")).divide(new BigInteger("4"));
                percentPerThreshold*=0.75;
                System.out.println("current progress: "+(int)currentPercentage+"%  " +"(Iteration "+i+")");
            }
            rolledNum = incrementRolledNum(rolledNum, numSides);
            sumRolledNum = getSumRolledNum(rolledNum);
            massFunction[sumRolledNum-minPossibleRoll] = massFunction[sumRolledNum-minPossibleRoll].add(getCountOfRoll(rolledNum));
        }
        System.out.println("current progress: 100% (Iteration "+numPossibleRolls+")");
    }
    void createPMF(){
        BigInteger totalNumRoles = powerOf(numSides, numDice);
        int minVal = numDice-numDroppedDice;
        int maxVal = (numDice-numDroppedDice)*numSides;
        PMF = new double[maxVal-minVal+1];
        for(int i = 0; i<=maxVal-minVal; i++){
            PMF[i]=divideTwoBigInt(massFunction[i], totalNumRoles);
        }
    }

    //helpers
    int[] createFirstRoll(int numKeptDice, int minSide){
        int[] rolledNum = new int[numKeptDice];
        for(int i = 1; i<numKeptDice;i++){
            rolledNum[i] = minSide;
        }
        rolledNum[0]=minSide-1;
        return rolledNum;
    }
    int[] incrementRolledNum(int[] originalRolledNum, int maxSide){
        if(originalRolledNum.length==0){
            return null;
        }
        int[] rolledNum = new int[originalRolledNum.length];
        rolledNum[0]=originalRolledNum[0]+1;
        if(rolledNum[0]>maxSide){
            for(int i = 1; i<rolledNum.length;i++){
                rolledNum[i]=originalRolledNum[i]+1;
                if(rolledNum[i]<=maxSide){
                    //we found where we aren't overflowing anymore
                    for(int j = 0; j<i;j++){
                        rolledNum[j]=rolledNum[i];
                    }
                    for(int j = i+1; j<originalRolledNum.length;j++){
                        rolledNum[j]=originalRolledNum[j];
                    }
                    break;
                }   
            }
        }
        else{
            for(int i = 1; i<originalRolledNum.length; i++){
                rolledNum[i]=originalRolledNum[i];
            }
        }
        return rolledNum;
    }
    int getSumRolledNum(int[] rolledNum){
        int sum = 0;
        for(int i = 0; i<rolledNum.length; i++){
            sum+=rolledNum[i];
        }
        return sum;
    }
    BigInteger getCountOfRoll(int[] rolledNum){
        BigInteger numWithoutAccountDuplicates = getFactorial(numDice);
        BigInteger totalCount = BigInteger.ZERO;
        int[] numDuplicatesKeptDice = getCountDuplicates(rolledNum);
        int interruptRolledSide = findInterruptSide(rolledNum);
        int[] numDupicatesDroppedDice = new int[numSides];
        int[] rolledNumDroppedDice = createFirstRoll(numDroppedDice,1);
        BigInteger numPossibleRollsDroppedDice = choose(numDroppedDice+interruptRolledSide-1,interruptRolledSide-1);
        int validBiggestSidesDroppedDice = interruptRolledSide;
        if(!advantage){
            rolledNumDroppedDice = createFirstRoll(numDroppedDice,interruptRolledSide);
            numPossibleRollsDroppedDice = choose(numDroppedDice+(numSides-interruptRolledSide),(numSides-interruptRolledSide));
            validBiggestSidesDroppedDice = numSides;
        }
        for(BigInteger i = BigInteger.ZERO; i.compareTo(numPossibleRollsDroppedDice)!=0; i=i.add(BigInteger.ONE)){
            rolledNumDroppedDice = incrementRolledNum(rolledNumDroppedDice, validBiggestSidesDroppedDice);
            numDupicatesDroppedDice = getCountDuplicates(rolledNumDroppedDice);
            BigInteger accountForDuplucates = BigInteger.ONE;
            for(int j = 0; j<numSides;j++){
                int totalDupesforSidej = numDupicatesDroppedDice[j]+=numDuplicatesKeptDice[j];
                if(totalDupesforSidej>1){
                    accountForDuplucates = accountForDuplucates.multiply(getFactorial(totalDupesforSidej));
                }
            }
            // System.out.println("numer: "+numWithoutAccountDuplicates+"  denom: "+accountForDuplucates);
            // printArray(rolledNum);
            // printArray(rolledNumDroppedDice);
            // printArray(numDupicatesDroppedDice);
            // printArray(numDuplicatesKeptDice);
            totalCount = totalCount.add(numWithoutAccountDuplicates.divide(accountForDuplucates));
        }
        return totalCount;
    }
    int[] getCountDuplicates(int[] rolledNum){
        int[] numDuplicates = new int[numSides];
        if(rolledNum==null){
            return numDuplicates;
        }
        for(int i = rolledNum[rolledNum.length-1]-1; i<rolledNum[0];i++){
            for(int j = 0; j<rolledNum.length;j++){
                if(rolledNum[j]==i+1){
                    numDuplicates[i]++;
                }
            }
        }
        return numDuplicates;
    }
    int findInterruptSide(int[] rolledNum){
        if(advantage){
            return rolledNum[rolledNum.length-1];
        }
        return rolledNum[0];
    }
    BigInteger getFactorial(int number){
        if(factorialTable.length<number+1){
            BigInteger[] newFactorialTable = new BigInteger[number+1];
            int oldFactorialTableMaxIndex = factorialTable.length-1;
            for(int i = 0; i<factorialTable.length;i++){
                newFactorialTable[i]=factorialTable[i];
            }
            factorialTable=newFactorialTable;
            populateFactorialTable(oldFactorialTableMaxIndex);
        }
        return factorialTable[number];
    }
    void populateFactorialTable(int startingIndex){
        for(int i=startingIndex+1;i<factorialTable.length;i++){
            BigInteger iAsBigInt = new BigInteger(Integer.toString(i));
            factorialTable[i]=factorialTable[i-1].multiply(iAsBigInt);
        }
    }
    BigInteger powerOf(int base, int power){
        BigInteger baseBigInt = new BigInteger(Integer.toString(base));
        if(power==0){
            return BigInteger.ONE;
        }
        BigInteger returned = baseBigInt;
        for(int i = 1; i<power;i++){
            returned = returned.multiply(baseBigInt);
        }
        return returned;
    }
    BigInteger choose(int numerator, int denominator){
        if(numerator==denominator){
            return BigInteger.ONE;
        }
        BigInteger returned = BigInteger.ONE;
        if(numerator-denominator>denominator){
            denominator=numerator-denominator;
        }
        for(int i = numerator; i>denominator;i--){
            returned=returned.multiply(new BigInteger(Integer.toString(i)));
        }
        int remainingDenominator = numerator-denominator;
        if(remainingDenominator!=0){
            returned=returned.divide(getFactorial(remainingDenominator));
        }
        return returned;
    }
    double divideTwoBigInt(BigInteger numerator, BigInteger denominator){
        int baseNumerator = getBigIntBase(numerator);
        int baseDenominator = getBigIntBase(denominator);
        double OOMmodifier = getOOMBetweenTwoInts(baseNumerator, baseDenominator);
        double OOMdifference = getOOMBetweenBigInts(numerator, denominator, OOMmodifier);
        return (double)baseNumerator/baseDenominator * OOMdifference;
    }
    int getBigIntBase(BigInteger num){
        String numAsString = num.toString();
        int toInt = 0;
        for(int i = 0; i<9;i++){
            if(i>numAsString.length()-1){
                break;
            }
            toInt*=10;
            toInt+=(int)numAsString.charAt(i)-48;
        }
        return toInt;
    }
    double getOOMBetweenBigInts(BigInteger small, BigInteger large, double modifier){
        String smallAsString = small.toString();
        String largeAsString = large.toString();
        int OOMDiff = largeAsString.length()-smallAsString.length();
        double returned = modifier;
        for(int i = 0; i<OOMDiff;i++){
            returned*=0.1;
        }
        return returned;
    }
    double getOOMBetweenTwoInts(int small, int large){
        String smallAsString = Integer.toString(small);
        String largeAsString = Integer.toString(large);
        int OOMDiff = largeAsString.length()-smallAsString.length();
        double returned = 1;
        for(int i = 0; i<OOMDiff;i++){
            returned*=10;
        }
        return returned;
    }
    BigInteger[] getInitializedBigIntArray(int size){
        BigInteger[] returned = new BigInteger[size];
        for(int i = 0; i<size; i++){
            returned[i]=BigInteger.ZERO;
        }
        return returned;
    }

    //printers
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
        BigInteger total = BigInteger.ZERO;
        for(int i = 0; i<massFunction.length;i++){
            total=total.add(massFunction[i]);
        }
        System.out.println("Got: "+total+"/"+powerOf(numSides, numDice)+" Expected Dice Rolls");
    }
    void printAllInRows(){
        System.out.println("Number\tProbability\tTimes Rolled");
        for(int i = 0; i<PMF.length;i++){
            System.out.println(possibleRolls[i]+"\t"+toThreeDigitString(PMF[i])+"\t\t"+massFunction[i]);
        }
        System.out.print("\n");
    }
    String toThreeDigitString(double decimal){
        decimal*=100;
        if(decimal<0.001){
            return "<0.001";
        }
        String returned = Double.toString(decimal);
        int decimalLocation = returned.indexOf(".");
        if(decimalLocation==-1||returned.length()<=decimalLocation+5){
            return returned;
        }
        returned = returned.substring(0, decimalLocation+5);
        if(returned.charAt(decimalLocation+4)>=53){
           returned = roundDigitAtIndex(returned, 4, decimalLocation);
        }
        else{
            returned = returned.substring(0, decimalLocation+4);
        }
        return returned;
    }
    String roundDigitAtIndex(String number, int index, int decimalLocation){
        if(index==decimalLocation){
            index--;
        }
        int numAtIndex = number.charAt(decimalLocation+index);
        numAtIndex++;
        if(numAtIndex%58==0){
            return roundDigitAtIndex(number, index-1, decimalLocation);
        }
        return number.substring(0, decimalLocation+index-1)+(char)numAtIndex;
    }

    //archived
    /*
     * int[][] rollTableKeptDice;
     * void createMassFunction(){
        createRollTable();
        int numKeptDice = numDice-numDroppedDice;
        int minPossibleRoll = numKeptDice;
        int maxPossibleRoll = numKeptDice * numSides;
        massFunction = new int[maxPossibleRoll-minPossibleRoll+1];
        int[] rolledNum;
        int sumRolledNum = 0;
        int numPossibleRolls = choose(numKeptDice+numSides-1, numSides-1);
        for(int i = 0; i<numPossibleRolls;i++){
            rolledNum = rollTableKeptDice[i];
            sumRolledNum = getSumRolledNum(rolledNum);
            massFunction[sumRolledNum-minPossibleRoll]+=getCountOfRoll(rolledNum);
        }
    }
     * void createRollTable(){
        int numKeptDice = numDice-numDroppedDice;
        int numCombinations = choose(numKeptDice+numSides-1, numSides-1);
        rollTableKeptDice = new int[numCombinations][numKeptDice];
        rollTableKeptDice[0]=createFirstRoll(numKeptDice);
        rollTableKeptDice[0][0]++;//we started the first number at 0 cuz of earlier implementation
        for(int i = 1; i<numCombinations;i++){
            rollTableKeptDice[i] = incrementRolledNum(rollTableKeptDice[i-1], numSides);
        }
    }
     * void printRollTable(){
        for(int i = 0; i<rollTableKeptDice.length;i++){
            printArray(rollTableKeptDice[i]);
        }
    }
     * void printMassFunctionAsGraph(){//might want to make this for .txts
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
     */
}
