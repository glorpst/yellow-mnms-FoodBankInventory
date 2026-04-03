# Food Bank Inventory System

Template starter design for the inventory system.

## Dependencies for Development

There is a decent chance you have some of these dependencies, or have another method through your editor to streamline the process.

* [`Java Development Kit (JDK) 21`](https://adoptium.net/temurin/releases/?version=21)
* [`Apache Maven`](https://maven.apache.org/install.html)

**Optional Dependencies**
* [`Gluon Scene Builder`](https://gluonhq.com/products/scene-builder/) - Edits *.fxml files via drag-n-drop.
* [`DB Browser for SQLite`](https://sqlitebrowser.org/dl/) - GUI to view *.db file contents.

## Building and Running the App
After ensuring you have the necessary dependencies, run this command in the project root to compile & run the template app.
```bash
mvn clean javafx:run
```

## Project File Structure
* **Frontend (`src/main/resources/com/foodbank/views/Landing.fxml`):** This is the file to modify with the Gluon Scene Builder. Generally create a new, blank *.fxml file for each new "screen" or "view".
* **The Controller (`src/main/java/com/foodbank/controllers/LandingController.java`):** Handles the UI logic and elements such as button clicks.
* **The Model (`src/main/java/com/foodbank/models/FoodItem.java`):** Currently a template for a single piece of inventory.
* **The Database (`src/main/java/com/foodbank/models/DatabaseHandler.java`):** This is currently where all SQL queries are handled. May have to separate out into multiple files at some point.

## Current Status & Next Steps
The frontend and backend are properly communicating with each other, but they are in a bare minimum, incomplete state.

We can use the project feature inside Github via a Kanban Board if we would like to for planning and doling out tasks, location of "Projects" attached:
<img width="694" height="134" alt="image" src="https://github.com/user-attachments/assets/9ff3c51e-9991-43bb-a2e0-d3c97f20de07" />

**Tasks for the group:**
1. **UI:** Open `Landing.fxml` in Scene Builder, remove the test button, and design the actual Inventory/Donor dashboards.
2. **Logic:** Update `LandingController.java` to pull real text from the new UI TextFields instead of using the hardcoded mock data.
3. **Database:** Add `UPDATE` and `DELETE` as a part of `CRUD` on the methods to `DatabaseHandler.java`.

***Note:*** *The `foodbank.db` file is ignored by Git to prevent merge conflicts, as SQLite's databases are locally stored. The app will generate a fresh database if you do not have one. If you want to add things to the `.gitignore` that is personal to your system, use the `info/exclude` method instead.*
