var FunctionTS = /** @class */ (function () {
    function FunctionTS() {
    }
    return FunctionTS;
}());
function addition(a, b) {
    return a + b;
}
var result = addition(10, 30);
console.log(result);
//named function:A function declared with a name.
function greet() {
    console.log("welcome to typescript!!");
}
greet();
//Anonymous function: A function without a name, usually assigned to a variable.
var great = function () {
    console.log("Hello Rupali");
};
great();
//Arrow function: Introduced in ES6. Uses the => operator.
var adition = function (a, b) {
    return a + b;
};
console.log(adition(10, 20));
//Function with parameters:Parameters allow us to pass values into a function.
function employe(name, salary) {
    console.log(name, salary);
}
employe("Rupali", 80000);
// Function with return type:A function can return a value.
function getSalary() {
    return 5000;
}
var salary = getSalary();
console.log(salary);
//Optional parameters: A parameter can be optional using ?.
function emp(name, age) {
    console.log(name, age);
}
emp("Rahul");
emp("Priya", 30);
//Default parameters: A parameter gets a default value if the caller does not provide one.
function product(name, price) {
    if (price === void 0) { price = 30000; }
    console.log(name, price);
}
product("Trisha");
product("Trisha", 40000);
