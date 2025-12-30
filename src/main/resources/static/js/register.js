function validateForm(){

    const errors = [];

    try {

        const username = document.getElementById("username").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value.trim();
        const confirmPassword = document.getElementById("confirmPassword").value.trim();
        const hobbies = document.querySelectorAll('input[name="hobbies"]:checked');

        if(!username){
            errors.push("Username cannot be blank");
        }
        if(!(username.length >=3 && username.length <=20)){
            errors.push("Username must be between 3 and 20 characters.");
        }

        if(!email){
            errors.push("Email cannot be blank.");
        }else if(!email.includes("@") || !email.includes(".") || email.indexOf("@") > email.lastIndexOf(".") ){
            errors.push("Please enter a valid email address.");
        }

        if(!password){
            errors.push("Password cannot be blank.");
        }
        if(!(password.length>=6)){
            errors.push("Password must be min 6 characters.");
        }
        if(password && password !== confirmPassword){
            errors.push("Password and confirmation do not match.");

        }

        if(hobbies.length === 0 ){
            errors.push("Please select at least one hobby.");
        }

        if (errors.length > 0){
            displayClientErrors(errors);
            // Prevent form submission
            return false;
        }



    }catch(error){
        errors.push("Error handling form fields!");
        displayClientErrors(errors); //"bu satır olmayabilir.Review da yoktu çünkü" diye not düşmüşüm lab dan
        return false;

    }

    // No errors, allow form submission
    return true;

}
// This function displays client-side error messages in the error-messages-client box
function displayClientErrors(messages){
    const errorList = document.getElementById("error-list");
    const errorMessagesDiv = document.getElementById("error-messages-client");

    // Clear any previous error messages
    errorList.innerHTML = "";

    messages.forEach(message => {
        const li = document.createElement("li");
        li.textContent = message;
        errorList.appendChild(li);
    });

    errorMessagesDiv.style.display = "block";

    // Bunu ben ekledim Amazon Q Developer a sorarak
    errorMessagesDiv.scrollIntoView({behavior: "smooth",block:"center"});

}