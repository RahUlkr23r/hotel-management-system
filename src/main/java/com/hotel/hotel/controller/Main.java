// public class Main {    
// public static void main(String[] args) {    
//     int i=1;  
//     //outer while loop  
//     while(i<=10){    
//         //inner while loop  
//         int j=1;  
//         while(j<=10){  
//             System.out.print(i*j+" ");    
//             j++;    
//         }    
//         System.out.println();  
//     i++;  
//     }  
// }    
// }   



// public class Main {
//     public static void main(String[] args) {
//         int a = 0, b = 1, c, n = 10;

//         System.out.print(a + " " + b); // print first two numbers

//         for (int i = 2; i < n; i++) {
//             c = a + b;
//             System.out.print(" " + c);
//             a = b;
//             b = c;
//         }
//     }
// }


// public class Main {      
// static void checkPrime(int n){    
//   int i,m=0,flag=0;        
//   m=n/2;        
//   if(n==0||n==1){    
//    System.out.println(n+" is not a prime number");        
//   }else{    
//    for(i=2;i<=m;i++){        
//     if(n%i==0){        
//      System.out.println(n+" is not a prime number");        
//      flag=1;        
//      break;        
//     }        
//    }        
//    if(flag==0)  { System.out.println(n+" is a prime number"); }    
//   }//end of else    
// }    
//  public static void main(String args[]){      

//   checkPrime(6);    
//   checkPrime(20);    
// }      
// }  


// class Main {  
//     public static void main(String args[]) {  
//         int i, fact = 1;  
//         int number = 5;// It is the number to calculate the factorial  
//         for (i = 1; i <= number; i++) {  
//             fact = fact * i;  
//         }  
//         System.out.println("Factorial of " + number + " is: " + fact);  
//     }  
// }  

// import java.util.Scanner;

// import ch.qos.logback.core.pattern.parser.Node;

// public class Main{
//     private static class Node{
//         int value;
//          Node left;
//         Node  right;
//         public Node(int value){
//             this.value=value;
//             left=null;
//             right=null;
//         }
//         private Node root;
//         public void  populate(Scanner scanner){
//             System.out.println("Enter values to insert into the BST (type 'done' to finish):");
//              int value=Scanner.nextInt();
//              root=new Node(value);
//         }

//     }
}