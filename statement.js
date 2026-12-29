var StatementTS = /** @class */ (function () {
    function StatementTS() {
    }
    return StatementTS;
}());
//variable declaration:Used to declare variables.
var namee = "Rupali";
var age = 32;
//Expression statement:An expression that performs an operation.
var a = 10;
var b = 20;
var c = a + b;
console.log("Addition: " + c);
//Conditional statements: Used to execute code based on conditions.
///if statement:
var agee = 30;
if (agee >= 18) {
    console.log("Eligible");
}
//if-else statement:
if (agee >= 18) {
    console.log("Adult");
}
else {
    console.log("Minor");
}
//switch statement:
var statuss = 2;
switch (statuss) {
    case 1:
        console.log("Pending");
        break;
    case 2:
        console.log("Completed");
        break;
    default: console.log("Invalid");
}
//Looping Statement:Used to execute code repeatedly.
// for loop: Used when we know how many times we want to execute a block of code.
for (var i_1 = 1; i_1 <= 5; i_1++) {
    console.log(i_1);
}
// while loop: Executes the block of code repeatedly as long as the condition is true.
var j = 1;
while (j <= 3) {
    console.log(j);
    j++;
}
// do-while: Executes the block of code at least once, even if the condition is false.
var i = 1;
do {
    console.log(i);
    i++;
} while (i < 5);
// for-in: Used to iterate over the enumerable property keys of an object.
var employee = {
    id: 101,
    name: "Rupali",
    salary: 80000
};
for (var key in employee) {
    console.log(key, employee[key]);
}
// for-of: Used to iterate over iterable values such as arrays and strings.
var numbers = [10, 20, 30, 40];
for (var _i = 0, numbers_1 = numbers; _i < numbers_1.length; _i++) {
    var num = numbers_1[_i];
    console.log(num);
}
//or
var named = "Rupali";
for (var _a = 0, named_1 = named; _a < named_1.length; _a++) {
    var nem = named_1[_a];
    console.log(nem);
}
//jump statement:Used to change the normal flow of execution.
// 1. break: The break statement immediately terminates a loop or switch statement.
for (var i_2 = 1; i_2 < 5; i_2++) {
    if (i_2 === 3) {
        break;
    }
    console.log(i_2);
}
// 2. continue: it skips the current iteration and moves to the next iteration of the loop.
for (var i_3 = 1; i_3 < 5; i_3++) {
    if (i_3 === 3) {
        continue;
    }
    console.log(i_3);
}
// 3. return:The return statement terminates the execution of a function and optionally 
// sends a value back to the calling function.
function addition(a, b) {
    var result = a + b;
    return result;
}
var output = addition(10, 20);
console.log(output);
//or
function checkNumber(num) {
    console.log("start");
    if (num > 10) {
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
try {
    var a_1 = 10;
    var b_1 = 0;
    if (b_1 === 0) {
        throw new Error("Cannot devide by 0.");
    }
    console.log(a_1 / b_1);
}
catch (error) {
    console.log("Error", error);
}
finally {
    console.log("Execution completed.");
}
