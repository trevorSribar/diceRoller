public class BadDiceRoller {
  public static void main(String args[]) {
    BadDiceRoller runner = new BadDiceRoller();
    runner.setNumDice(8);
    runner.setNumDropped(0);
    runner.setValidRolesD6();
    runner.runAndPrintVals();
  }
  
  int[] validRoles = {1,2,3,4,5,6};
  int numDice = 4;
  int numDropped = 1;
  
  void setValidRoles(int[] roles){
      validRoles = new int[roles.length];
      for(int i = 0; i<validRoles.length; i++){
          validRoles[i] = roles[i];
      }
  }
  void setValidRoles(int x){
    validRoles = new int[x];
    for(int i = 1; i<=x;i++){
        validRoles[i-1]=i;
    }
  }
  void setValidRolesD6(){
    setValidRoles(6);
  }
  void setValidRolesD8(){
    setValidRoles(8);
  }
  void setValidRolesD4(){
    setValidRoles(4);
  }
  void setValidRolesD10(){
    setValidRoles(10);
  }
  void setValidRolesD12(){
    setValidRoles(12);
  }
  void setValidRolesD20(){
    setValidRoles(20);
  }
  void setNumDice(int diceNumber){
      numDice=diceNumber;
  }
  void setNumDropped(int numberDroppedDice){
      numDropped = numberDroppedDice;
  }
  int powerOf(int x, int power){
    if(power == 0){
        return 1;
    }
    int returned = x;
    for(int i = 1; i<power;i++){
        int lastVal = returned;
        returned*=x;
        if(lastVal>returned){
            System.out.println("FATAL ERROR: POWER FOR SIZE NO LONGER FIT IN 32 BITS");
            return -1;
        }
    }
    return returned;
  }
  
  
  int[][] createTable(){
      int numSides = validRoles.length;
      int tableHeight = powerOf(numSides, numDice);
      int[][] table = new int[tableHeight][numDice];
      for(int i = 0; i<tableHeight;i++){
          for(int j = 0; j<numDice;j++){
              table[i][j]=validRoles[(i/(powerOf(numSides,j)))%numSides];
          }
      }
      return table;
  }
  int[][] removeDroppedDice(int[][] table){
      for(int i = 0; i<table.length;i++){
          int smallestIndex = 0;
          int smallest = table[i][0];
          for(int j = 1; j<table[0].length;j++){
              if(table[i][j]!=0 && smallest>table[i][j]){
                  smallest = table[i][j];
                  smallestIndex = j;
              }
          }
          table[i][smallestIndex]=0;
      }
      return table;
  }
  int[] TableDiceAdded(int[][] table){
    int[] addedVals = new int[table.length];
      for(int i = 0; i<table.length;i++){
          for(int j=0; j<table[0].length;j++){
              addedVals[i]+=table[i][j];
          }
      }
      return addedVals;
  }
  int countNumberOfRollsEqualToX(int[] table, int x){
      int numberOfRolls = 0;
      for(int i = 0; i<table.length;i++){
          if(table[i]==x){
              numberOfRolls++;
          }
      }
      return numberOfRolls;
  }
  int[] countNumberOfEachRoll(int[] tableOfAddedDice){
    int minimumRoll = (numDice-numDropped) * validRoles[0];
    int maximumRoll = (numDice-numDropped) * validRoles[validRoles.length-1];
    int[] numEachRoll = new int[maximumRoll-minimumRoll+1];
    for(int i = minimumRoll; i<=maximumRoll; i++){
        numEachRoll[i-minimumRoll] = countNumberOfRollsEqualToX(tableOfAddedDice, i);
        System.out.print(i+"\t");
    }
    System.out.println("\n----------");
    return numEachRoll;
  }
  double[] getProbabilityEachRoll(int[] tableOfEachRoll){
    double[] probabilityOfEachRoll = new double[tableOfEachRoll.length];
    int totalNumberOfRolls = powerOf(validRoles.length, numDice);
    for(int i = 0; i<tableOfEachRoll.length;i++){
        probabilityOfEachRoll[i] = (double)tableOfEachRoll[i]/(double)totalNumberOfRolls;
    }
    return probabilityOfEachRoll;
  }
  void runAndPrintVals(){
      int[][] table = createTable();
      for(int i = 0; i<numDropped; i++){
          removeDroppedDice(table);
      }
      int[] finalVals = TableDiceAdded(table);
      int[] numEachRoll = countNumberOfEachRoll(finalVals);
      printArray(numEachRoll);
      double[] probabilityOfEachRoll = getProbabilityEachRoll(numEachRoll);
      printProbabilityAsPercent(probabilityOfEachRoll);
      //printRawProbabilityArray(probabilityOfEachRoll);
  }
  
  void printArray(int[] arr){
      for(int i = 0; i<arr.length;i++){
          System.out.print(arr[i]+"\t");
      }
      System.out.println("\n-------");
  }
  void print2DArray(int[][] arr){
    System.out.println("Printing 2d array:");
    for(int i = 0; i<arr.length;i++){
        for(int j = 0; j<arr[i].length;j++){
            System.out.print(arr[i][j]+"\t");
        }
        System.out.print("\n");
    }
    System.out.println("Done printing 2d array");
  }
  void printProbabilityAsPercent(double[] arr){
    for(int i = 0; i<arr.length;i++){
        double toPrint = arr[i]*100*1000;
        int truncade = (int) toPrint;
        toPrint = 0.001*(double)truncade;
        System.out.print(toPrint+"\t");
    }
    System.out.println("\n-------");
  }
  void printRawProbabilityArray(double[] arr){
    for(int i = 0; i<arr.length;i++){
          System.out.print(arr[i]+"\t");
      }
      System.out.println("\n-------");
  }
  double threeDecimalFormat(double x){
    x=x*1000;
    int truncade = (int) x;
    x = truncade * 0.001;
    return x;
  }
}
