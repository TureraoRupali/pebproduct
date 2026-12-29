class StatementTS{

}

//variable declaration:Used to declare variables.
let namee:string="Rupali";
const age:number=32;

//Expression statement:An expression that performs an operation.
let a=10;
let b=20;
let c=a+b;
console.log("Addition: "+c);

//Conditional statements: Used to execute code based on conditions.
///if statement:
let agee:number=30;
if(agee>=18){
    console.log("Eligible");
}

//if-else statement:
if(agee>=18){
    console.log("Adult");
}else{
    console.log("Minor");
}

//switch statement:
let statuss=2;
switch(statuss){
    case 1:console.log("Pending");
    break;

    case 2:console.log("Completed");
    break;

    default:console.log("Invalid");
}

//Looping Statement:Used to execute code repeatedly.
// for loop: Used when we know how many times we want to execute a block of code.
for(let i=1;i<=5;i++){
    console.log(i);
}
// while loop: Executes the block of code repeatedly as long as the condition is true.
let j=1;
while(j<=3){
    console.log(j);
    j++;
}

// do-while: Executes the block of code at least once, even if the condition is false.
let i=1;
do{
    console.log(i);
    i++;
}while(i<5);

// for-in: Used to iterate over the enumerable property keys of an object.
let employee={
    id:101,
    name:"Rupali",
    salary:80000
}
for(let key in employee){
    console.log(key,employee[key as keyof typeof employee]);
}

// for-of: Used to iterate over iterable values such as arrays and strings.
let numbers=[10,20,30,40];
for (let num of numbers){
    console.log(num);
}
//or
let named="Rupali";
for(let nem of named){
    console.log(nem);
}

//jump statement:Used to change the normal flow of execution.
// 1. break: The break statement immediately terminates a loop or switch statement.
for(let i=1;i<5;i++){
    if(i===3){
        break;
    }
    console.log(i)
}

// 2. continue: it skips the current iteration and moves to the next iteration of the loop.
for(let i=1;i<5;i++){
    if(i===3){
        continue;
    }
    console.log(i)
}
// 3. return:The return statement terminates the execution of a function and optionally 
// sends a value back to the calling function.
function add(a:number,b:number){
    let result=a+b;
    return result;
}

let output=add(10,20);
console.log(output);

//or
function checkNumber(num:number):void{
 console.log("start");
 if(num>10){
    return;
 }
 console.log("End");
}
checkNumber(20);

//Exception handling statements: Used to handle runtime errors.
// - try
// - catch
// - finally
// - throw
try{
    let a=10;
    let b=0;

    if(b===0){
        throw new Error("Cannot devide by 0.")
    }
    console.log(a/b);
} catch(error){
    console.log("Error", error);
} finally{
    console.log("Execution completed.");
}

//Block statement: A block statement groups multiple statements inside { }.







