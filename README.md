# Trash2Cash
Trash2Cash is a smart waste management system that aims to helps users find practical ways to manage their unwanted items, turn recyclable and reusable waste into potential income, as well as identifies waste items through uploaded photos. 
It provides recommendations like DIY suggestions for recycling, reuse, selling price or it's proper disposal. 

Many individuals and communities struggle with improper waste management, often discarding unwanted items immediately because they lack accessible information on proper waste segregation, safe disposal, and the potential economic or practical value of recyclable materials. This challenge is commonly experienced by households, students, individuals, small business, and waste collectors who deal with everyday waste but lack practical tools to identify recyclable items, estimate their market value, or find creative ways to repurpose them. Addressing this problem is crucial to reducing overall waste, promoting environmental awareness, and encouraging a more sustainable and resourceful community by helping users turn recyclable and reusable waste into useful products or potential income. 

OBJECTIVES:
   - Encourage proper waste segregation and responsible waste disposal
   - Help users identify different potential uses and value of unwanted items.
   - Provide accessible recycling and upcycling recommendations.
   - Promote the reuse and recovery of materials instead of immediately discarding them.

TARGET BENEFICIARIES:

Trash2Cash primarily targets households, students, individuals, small businesses, and waste collectors who want to manage unwanted materials more responsibly.

The system aims to help users identify recyclable and reusable waste, discover opportunities to turn unwanted materials into useful products, estimate their potential market value, and learn proper recycling and disposal practices.

Through this system, Trash2Cash aims to promote environmental awareness, reduce waste, and encourage a more sustainable and resourceful community.

Primary Target Users:

- Households and Individuals – People who want to identify recyclable materials and practice proper waste management.
- Students – Learners who want to develop environmental awareness and responsible recycling habits.

Secondary Target Users:

- Small Businesses – Businesses that want to manage recyclable materials and explore additional income opportunities.
- Waste Collectors – People who collect and sell recyclable materials.
- Environmental Organizations – Groups that promote recycling and sustainable waste management.

MAIN FEATURES:
  - Allows the users to submit multiple images, descriptions, and conditions.
  - uses an external API to identify item material categories.
  - Provides a secure login system where registered users can access the Trash2Cash application using their email and password.
  - Uses Image Recognition API to Identify uploaded waste images classify materials into categories such as plastic, paper, glass, metal and other waste materials.
  - Provides creative DIY recommendations and suggests useful or sellable products that can be made from identified waste materials.
  - Help users estimate the market value pf recyclable materials based on their type, quantity, weight, and condition.
  - Calculates production costs, suggest selling prices, and potential earnings from uncycled products.
  - Recommends proper recycling methods and safe disposal practices for materials that cannot be reused or uncycled.

TECHNOLOGIES USED:

- Java – Backend development and system logic.
- HTML – Webpage structure.
- CSS – Website design and layout.
- JavaScript – Frontend interactions and communication with the backend.
- Gemini API – Image-based waste material identification.
- Visual Studio Code – Development environment.
- Web Browser – Used to access and test the application.


TEAM MEMBERS

- *Marc Justin E. Gonzales* – Lead Programmer, Frontend, Backend
- *Kathleen P. Lontok* – Frontend, Project Proposal, Backend
- *Althea Jayne I. Jayawon* – Documentation, Frontend, Backend

OOP CONCEPTS DEMONSTRATED
- *Classes and Objects* – Used to organize system components such as WasteMaterial, WasteItem, PlasticMaterial, and MaterialFactory.
- *Methods* – Perform specific tasks such as creating material objects and providing recycling or disposal instructions.
- *Encapsulation* – Protects data through private fields, getters, setters, and input validation.
- *Inheritance* – Allows specific material classes to inherit common properties and methods from WasteMaterial.
- *Polymorphism* – Allows different waste material objects to provide their own implementations of overridden methods.
- *Abstraction* – Uses the abstract WasteMaterial class to define common behavior for different waste materials.
- *Exception Handling* – Handles invalid inputs, such as negative weight or quantity below one.

INSTRUCTIONS FOR RUNNING THE PROGRAM:
Prerequisites
- Java Development Kit (JDK)
- Visual Studio Code or another Java-compatible development environment
- Google Gemini API key
- Web browser

STEPS:
1. Open the Trash2Cash project folder in Visual Studio Code.
2. Make sure the required Java files and project resources are present.
3. Configure the Gemini API key according to the project's configuration.
4. Compile the Java source files using the project's configured build process.
5. Open the terminal in the project directory.
6. Run the application.
7. Wait until the terminal displays that Trash2Cash is running.
8. Open your web browser and visit http://localhost:8080.
9. Log in or create an account.
10. Upload a waste item, enter its details, and click *Analyze My Items* to view the recommendations.
    
SAMPLE SCREENSHOTS

### Landing Page
![Screenshot 1](Screenshot%202026-12-06%20192353.png)
### Log in Page
![Screenshot 2](Screenshot%202026-12-06%20192448.png)
### Upload Page
![Screenshot 3](Screenshot%202026-12-06%20192552.png)
![Screenshot 4](Screenshot%202026-12-06%20192640.png)
### Analysis Result
![Screenshot 5](Screenshot%202026-12-06%20192753.png)
### Recommendations
![Screenshot 6](Screenshot%202026-12-06%20192847.png)

KNOWN LIMITATIONS:
- Required Description: Users must provide a description of the waste item before proceeding with the analysis.
- No Forgot Password Feature: The system currently does not have a password recovery or reset option. Users cannot recover their accounts through an automated forgot-password feature.
- Accurate Weight Input: Users must enter the correct weight of the waste material to receive a more reliable price estimate and calculation. Incorrect weight may affect the results.
- Gemini API Dependency: Waste identification depends on the availability of the Gemini API and a valid API key.

FUTURE IMPROVEMENTS:
Add more waste material categories for better identification.
Improve image recognition accuracy.
Include actual recycling centers and nearby waste collection facilities.
Add updated local recycling prices.
Provide visual examples of upcycling projects.
Improve the user interface and overall user experience.
Add user history to track previously analyzed waste items.

PROJECT CONTRIBUTORS

*Developed by:*
- Marc Justin E. Gonzales
- Kathleen P. Lontok
- Althea Jayne I. Jayawon

Project: Trash2Cash – A Smart Waste Management System
Purpose: To promote responsible waste management by helping people identify, reuse, recycle, and discover the potential value of unwanted materials.







