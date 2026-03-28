package Project;

import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ORDER DLL
class Order{
    int orderId;
    int deliveryTime;
    int totalAmount;
    String orderDateTime;
    List<String> items;
    Order next;
    Order prev;

    Order(int id,int time,int amount,List<String> items,String dateTime){
        this.orderId=id;
        this.deliveryTime=time;
        this.totalAmount=amount;
        this.items=items;
        this.orderDateTime=dateTime;
    }
}

// DELIVERY PARTNER CLL
class DeliveryPartner{
    String name;
    DeliveryPartner next;

    DeliveryPartner(String name){
        this.name=name;
    }
}

public class FOODDELIVERY {

static Scanner sc=new Scanner(System.in);

// ARRAYS
static String[] restaurants={
"Biryani House","Pizza Hub","Burger Point",
"South Spice","Chinese Bowl","Cafe Delight"
};

static double[] ratings={4.5,4.2,4.0,4.3,4.1,4.6};

static String[][] menus={
{"Chicken Biryani","Mutton Biryani","Egg Biryani","Veg Biryani","Fried Rice"},
{"Veg Pizza","Cheese Pizza","Paneer Pizza","Farmhouse Pizza","Mexican Pizza"},
{"Veg Burger","Chicken Burger","Cheese Burger","Double Patty","Fries"},
{"Dosa","Idli","Vada","Upma","Pongal"},
{"Noodles","Manchurian","Fried Rice","Schezwan Rice","Spring Rolls"},
{"Cold Coffee","Brownie","Sandwich","Pasta","Garlic Bread"}
};

static int[][] prices={
{250,350,180,150,200},
{200,300,280,320,340},
{100,180,200,250,300},
{60,50,40,70,80},
{120,150,140,160,110},
{90,120,150,180,130}
};

// STACK CART
static Stack<String> cart=new Stack<>();
static Stack<Integer> priceStack=new Stack<>();

// QUEUE
static Queue<Integer> orderQueue=new LinkedList<>();

// DLL
static Order head=null;
static Order tail=null;

// CLL
static DeliveryPartner partnerHead=null;
static DeliveryPartner currentPartner=null;

public static void main(String args[]){

addPartner("Rahul");
addPartner("Amit");
addPartner("Suresh");
addPartner("Kiran");

int ch;

do{

System.out.println("\n===== FOOD DELIVERY APP =====");
System.out.println("1 View Restaurants");
System.out.println("2 Search Restaurant");
System.out.println("3 Sort Restaurants by Rating");
System.out.println("4 Add Items to Cart");
System.out.println("5 View Cart");
System.out.println("6 Remove Item from Cart");
System.out.println("7 Place Order");
System.out.println("8 View Order History");
System.out.println("9 Process Order Queue");
System.out.println("10 View Orders From File");
System.out.println("0 Exit");

ch=sc.nextInt();

switch(ch){

case 1:viewRestaurants();break;
case 2:searchRestaurant();break;
case 3:bubbleSortRatings();break;
case 4:selectRestaurant();break;
case 5:viewCart();break;
case 6:removeFromCart();break;
case 7:placeOrder();break;
case 8:viewHistory();break;
case 9:processQueue();break;
case 10:readFile();break;
case 0:System.out.println("Exiting");break;
default:System.out.println("Invalid");
}

}while(ch!=0);

System.out.println("Thank you");
}

// VIEW RESTAURANTS
static void viewRestaurants(){
for(int i=0;i<restaurants.length;i++)
System.out.println((i+1)+" "+restaurants[i]+" Rating:"+ratings[i]);
}

// BINARY SEARCH
static void searchRestaurant(){

System.out.println("Enter Restaurant ID");
int id=sc.nextInt();

int index=binarySearch(id);

if(index==-1)
System.out.println("Restaurant not found");
else
System.out.println("Found: "+restaurants[index]);
}

static int binarySearch(int id){

int low=0,high=restaurants.length-1;

while(low<=high){
int mid=(low+high)/2;

if(mid+1==id) return mid;
else if(id<mid+1) high=mid-1;
else low=mid+1;
}

return -1;
}

// BUBBLE SORT
static void bubbleSortRatings(){

for(int i=0;i<ratings.length-1;i++){
for(int j=0;j<ratings.length-i-1;j++){

if(ratings[j]<ratings[j+1]){

double temp=ratings[j];
ratings[j]=ratings[j+1];
ratings[j+1]=temp;

String t=restaurants[j];
restaurants[j]=restaurants[j+1];
restaurants[j+1]=t;
}
}
}

System.out.println("Sorted by Rating");
viewRestaurants();
}

// SELECT RESTAURANT
static void selectRestaurant(){

viewRestaurants();
System.out.println("Select Restaurant");
int r=sc.nextInt()-1;

int choice;

do{

System.out.println("\nMenu");

for(int i=0;i<menus[r].length;i++)
System.out.println((i+1)+" "+menus[r][i]+" Rs."+prices[r][i]);

System.out.println("0 Finish");

choice=sc.nextInt();

if(choice==0)break;

System.out.println("Enter plates");
int plates=sc.nextInt();

int itemPrice=prices[r][choice-1]*plates;

String itemName=menus[r][choice-1]+"(plates="+plates+")";

cart.push(itemName);
priceStack.push(itemPrice);

System.out.println("Added to cart");

}while(true);
}

// VIEW CART
static void viewCart(){

if(cart.isEmpty()){
System.out.println("Cart Empty");
return;
}

int total=0;

for(int i=0;i<cart.size();i++){
System.out.println((i+1)+" "+cart.get(i)+" Rs."+priceStack.get(i));
total+=priceStack.get(i);
}

System.out.println("Total Bill Rs."+total);
}

// REMOVE CART
static void removeFromCart(){

viewCart();

System.out.println("Enter item number");
int i=sc.nextInt()-1;

if(i>=0 && i<cart.size()){
cart.remove(i);
priceStack.remove(i);
System.out.println("Removed");
}
}

// ✅ GENERATE UNIQUE ORDER ID (FILE BASED)
static int getNextOrderId() {
    try {
        File file = new File("src/mypackage2/orderCounter.txt");

        LocalDate today = LocalDate.now();
        String datePart = today.toString().replace("-", "");

        int counter = 1;

        if(file.exists()) {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line = br.readLine();
            br.close();

            if(line != null) {
                String[] parts = line.split("-");
                String lastDate = parts[0];
                int lastCounter = Integer.parseInt(parts[1]);

                if(lastDate.equals(datePart)) {
                    counter = lastCounter + 1;
                }
            }
        }

        FileWriter fw = new FileWriter(file);
        fw.write(datePart + "-" + counter);
        fw.close();

        String orderIdStr = datePart + String.format("%02d", counter);
        return Integer.parseInt(orderIdStr);

    } catch(Exception e) {
        System.out.println("Error generating Order ID");
        return new Random().nextInt(10000);
    }
}

// PLACE ORDER
static void placeOrder(){

if(cart.isEmpty()){
System.out.println("Cart empty");
return;
}

int total=0;

List<String> items=new ArrayList<>(cart);

while(!priceStack.isEmpty())
total+=priceStack.pop();

cart.clear();

// DATE TIME
LocalDateTime now=LocalDateTime.now();
DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
String dateTime=now.format(formatter);

// UNIQUE ORDER ID
int orderId = getNextOrderId();

int time=new Random().nextInt(30)+10;

String partner=assignPartner();

addOrderHistory(orderId,time,total,items,dateTime);

orderQueue.add(orderId);

saveToFile(orderId,items,total,time,partner,dateTime);

generateReceipt(orderId,items,total,time,partner,dateTime);
}

// RECEIPT
static void generateReceipt(int id,List<String> items,int total,int time,String partner,String dateTime){

System.out.println("\n------ BILL RECEIPT ------");
System.out.println("Order ID:"+id);
System.out.println("Date:"+dateTime);

for(String s:items)
System.out.println("- "+s);

System.out.println("Total Rs."+total);
System.out.println("Delivery Time "+time+" minutes");
System.out.println("Partner "+partner);
}

// ORDER HISTORY
static void addOrderHistory(int id,int time,int amount,List<String> items,String dateTime){

Order newOrder=new Order(id,time,amount,items,dateTime);

if(head==null) head=tail=newOrder;
else{
tail.next=newOrder;
newOrder.prev=tail;
tail=newOrder;
}
}

static void viewHistory(){

Order temp=head;

while(temp!=null){
System.out.println("Order "+temp.orderId+
" Date "+temp.orderDateTime+
" Bill "+temp.totalAmount);
temp=temp.next;
}
}

// QUEUE
static void processQueue(){

if(orderQueue.isEmpty()){
System.out.println("No orders");
return;
}

int id=orderQueue.remove();
System.out.println("Processing Order "+id);
}

// CLL
static void addPartner(String name){
DeliveryPartner p=new DeliveryPartner(name);

if(partnerHead==null){
partnerHead=p;
partnerHead.next=partnerHead;
currentPartner=partnerHead;
}else{
DeliveryPartner temp=partnerHead;
while(temp.next!=partnerHead)
temp=temp.next;

temp.next=p;
p.next=partnerHead;
}
}

static String assignPartner(){
String name=currentPartner.name;
currentPartner=currentPartner.next;
return name;
}

// FILE WRITE
static void saveToFile(int id,List<String> items,int total,int time,String partner,String dateTime){

try{
FileWriter fw=new FileWriter("src/Project/Orders.txt",true);

fw.write("Order ID:"+id+"\n");
fw.write("Date:"+dateTime+"\n");

for(String s:items)
fw.write("- "+s+"\n");

fw.write("Total:"+total+"\n");
fw.write("Time:"+time+"\n");
fw.write("Partner:"+partner+"\n");
fw.write("----------------\n");

fw.close();

}catch(Exception e){
System.out.println("File error");
}
}

// FILE READ
static void readFile(){

try{
BufferedReader br=new BufferedReader(new FileReader("src/Project/Orders.txt"));

String line;
while((line=br.readLine())!=null)
System.out.println(line);

br.close();

}catch(Exception e){
System.out.println("Error reading file");
}
}
}