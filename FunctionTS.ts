class FunctionTS{

}
function addition(a:number,b:number):number{
    return a+b;
}
let result=addition(10,30);
console.log(result);

//named function:A function declared with a name.
function greet():void{
    console.log("welcome to typescript!!");
}
greet();

//Anonymous function: A function without a name, usually assigned to a variable.
let great=function():void{
    console.log("Hello Rupali");
}
great();

//Arrow function: Introduced in ES6. Uses the => operator.
let adition=(a:number,b:number)=>{
    return a+b;
}
console.log(adition(10,20));

//Function with parameters:Parameters allow us to pass values into a function.
function employe(name:string,salary:number):void{
 console.log(name,salary);
}
employe("Rupali",80000);

// Function with return type:A function can return a value.
function getSalary():number{
  return 5000;
}
let salary=getSalary();
console.log(salary);

//Optional parameters: A parameter can be optional using ?.
function emp(name:string,age?:number):void{
 console.log(name,age);
}
emp("Rahul");
emp("Priya",30);

//Default parameters: A parameter gets a default value if the caller does not provide one.
function product(name:string,price:number=30000):void{
    console.log(name,price);
}
product("Trisha");
product("Pooja",40000);

//Rest parameters:Used when we don't know how many arguments will be passed.

