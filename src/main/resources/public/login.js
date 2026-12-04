// Trash2Cash - login page
// After a failed sign in or sign up, the server sends the user back here with a code in the address,
// for example  login.html?mode=signup&error=exists  . This file shows the right tab and message.

const MESSAGES = {
  login: "Incorrect email or password.",
  name: "Please enter your name (up to 50 letters).",
  email: "Please enter a valid email address.",
  password: "Your password must be 8 to 100 characters long.",
  confirm: "The two passwords are not the same.",
  exists: "That email is already registered.",
  save: "Sorry, we could not save your account. Please try again."
};

const params = new URLSearchParams(window.location.search);
const isSignup = params.get("mode") === "signup";

// show the Create account tab when the address says so
if (isSignup) {
  document.querySelector("#tab-signup").checked = true;
}

// show the error message (only codes we know, never text from the address)
const code = params.get("error");
if (code && MESSAGES[code]) {
  const box = document.querySelector(isSignup ? "#signup-error" : "#signin-error");
  box.textContent = MESSAGES[code];
  box.classList.remove("hide");
}
