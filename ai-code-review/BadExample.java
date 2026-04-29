public class BadExample{
public static void main(String[] args){
int arr[]={1,2,3,4,5};
int sum=0;
for(int i=0;i<arr.length;i++){
for(int j=0;j<arr.length;j++){
if(arr[i]==arr[j]){
System.out.println("same");
}
}
}
for(int i=0;i<arr.length;i++){
sum+=arr[i];
}
System.out.println(sum);
}
}