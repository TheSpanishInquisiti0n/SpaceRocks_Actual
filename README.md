# SpaceRocks
The (Proprietary) new software running everyones favorite retro arcade shooter SpaceRocks! (totally not an asteroids clone shhhhh)

## Administrative Information

For CSCI-4448/5558 Object Oriented Analysis and Design

Authored entirely by Sam Shoemaker

Code Interview: Tuesday, December 1 2026 at 11:00am on Zoom

How to run: Run RunTest.java using Java 25, this project was coded using OpenJDK 25, but should theoretically also work on newer versions as well

The contributors list on this repository might mark claude as a contributor, that is because I used it to transfer this repository over from the old copy after my group split, you will see that I am responsible for writing all the code.

## Project Description
 
This project is a Java based, OO extension of the arcade game Asteroids with added powerups and different types of enemies and powerups. The player of this game will control a spaceship which can rotate, move around, and fire projectiles which will interact with the other objects (Asteroid variations and UFOs) by breaking asteroids up into smaller pieces until they are eventually destroyed or killing UFOs. Any collision of the player's ship to an enemy will kill the player and end the game with a score calculated by point values associated with picking up powerups, killing enemies, and surviving. The game, much like its parent game, will increase in difficulty as time goes on by adding more and more enemies to the screen at a time. The objective is to ultimately reach a high score as this game does not have a set win condition.
 
## Key Features:
 
- A player controlled ship with movement, rotation, and a shooting mechanics

- Asteroids that will break into 2 smaller child asteroids when destroyed. child asteroids will not break apart

- UFOs that will appear periodically and shoot at the player

- Collision between the ship and asteroids/ufos

- Collision between the projectiles fired by the ship and the Enemy objects

- Powerups that will increase enemy speed, teleport entities, change the shooting strategy of entities, and give shields.

- A game class that will handle the main game logic loop much like the polymorphia class in HW2

- Graphical interface in a window that gets opened through running the code

    - This includes sub-interfaces, like a pause menu, settings, game over, controls, and a title screen

- A scoring system based on the amount of points the player receives from shooting enemies, surviving, and picking up powerups
 
This Project was implemented using OO principles, with distinct classes representing the entities within the game, these inherit from abstract classes when possible for concepts like an enemy, where all the UFO's and Asteroids share at least some common logic.


## Test Coverage Photo

![Test Coverage Screenshot](Tests.png)

## Class Structure Diagram

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    %% ===== Core =====
    class RunTest
    class SpaceRocks
    class GameContext{
        <<interface>>
    }
    class GameWindow
    class GamePanel
    class Fonts
    note for Fonts "every screen and the in-game score draw their text with Fonts"

    %% ===== States =====
    class GameState{
        <<interface>>
    }
    class TitleState
    class ControlsState
    class PlayState
    class PauseState
    class GameOverState
    class Spawner

    %% ===== Game objects =====
    class Entity{
        <<abstract>>
    }
    class Builder{
        <<nested in Entity>>
    }
    class Enemy{
        <<abstract>>
    }
    class HitBox
    class Sprite
    class Player
    class Bullet
    class Asteroid
    class Ufo
    class PowerUp
    class EntityFactory

    %% ===== Strategies =====
    class FireStrategy{
        <<interface>>
    }
    class SingleShot
    class TripleShot
    class PowerEffect{
        <<interface>>
    }
    class ShieldEffect
    class SpeedEffect
    class TripleShotEffect
    class TeleportEffect

    %% ===== Core relationships =====
    RunTest ..> SpaceRocks : launches
    GameContext <|.. SpaceRocks
    SpaceRocks *-- GameWindow : creates
    GameWindow *-- GamePanel : contains
    GameWindow ..> Sprite : draws window icon with
    GamePanel --> SpaceRocks : forwards draw and keys
    SpaceRocks --> GameState : current state

    %% ===== States =====
    GameState <|.. TitleState
    GameState <|.. ControlsState
    GameState <|.. PlayState
    GameState <|.. PauseState
    GameState <|.. GameOverState
    TitleState --> GameContext : changes state through
    ControlsState --> GameContext : changes state through
    PlayState --> GameContext : changes state through
    PauseState --> GameContext : changes state through
    GameOverState --> GameContext : changes state through
    PauseState --> PlayState : holds and draws behind menu

    %% ===== What PlayState owns =====
    PlayState "1" *-- "1" Player
    PlayState "1" *-- "*" Entity : enemies, bullets, power-ups
    PlayState "1" *-- "1" Spawner : asks what to spawn each frame
    PlayState --> EntityFactory : bullets and asteroid children
    Spawner --> EntityFactory : enemies and power-up drops
    Spawner ..> PowerEffect : some enemies spawn with one

    %% ===== Factory and builder =====
    EntityFactory ..> Asteroid : creates
    EntityFactory ..> Ufo : creates
    EntityFactory ..> Bullet : creates
    EntityFactory ..> PowerUp : creates
    EntityFactory ..> PowerEffect : picks random drops
    EntityFactory ..> Builder : fills in
    Entity ..> Builder : built from

    %% ===== What every Entity has =====
    Entity "1" *-- "1" HitBox
    Entity "1" *-- "1" Sprite
    Entity --> FireStrategy : shoots with
    Player *-- Sprite : second picture with the flame on
    Bullet --> Entity : owner, never hurts it
    Ufo ..> Player : aims at and shoots

    %% ===== Strategy: firing =====
    FireStrategy <|.. SingleShot
    FireStrategy <|.. TripleShot
    FireStrategy ..> EntityFactory : makes bullets through

    %% ===== Strategy: power-ups =====
    PowerUp --> PowerEffect : delegates its effect to
    PowerEffect <|.. ShieldEffect
    PowerEffect <|.. SpeedEffect
    PowerEffect <|.. TripleShotEffect
    PowerEffect <|.. TeleportEffect
    PowerEffect ..> Entity : changes whoever picks it up
    TripleShotEffect ..> TripleShot : hands out

    %% ===== Inheritance =====
    Entity <|-- Player
    Entity <|-- Bullet
    Entity <|-- Enemy
    Entity <|-- PowerUp
    Enemy <|-- Asteroid
    Enemy <|-- Ufo
```

<details>
<summary><h2>Legend for Class Structure Diagram</h2></summary>

| Symbol | Name | Meaning in this diagram |
|---|---|---|
| `<<interface>>` | Interface | Defines methods that implementing classes must provide (e.g. `GameState`). |
| `<<abstract>>` | Abstract class | Can't be created directly; only its subclasses can (e.g. `Entity`, `Enemy`). |
| `<<nested in Entity>>` | Nested class | A class written inside another class (`Builder` lives inside `Entity` and is used as `Entity.Builder`). |
| note | Note | A comment on the diagram, not a class (e.g. the note on `Fonts`). |
| `<\|--` | Inheritance | The class on the right extends the class on the left (e.g. `Enemy <\|-- Asteroid`). |
| `<\|..` | Realization | The class on the right implements the interface on the left (e.g. `GameState <\|.. PlayState`). |
| `*--` | Composition | The owner creates and controls the other class; it lives and dies with the owner (e.g. `PlayState *-- Player`). |
| `-->` | Association | The class holds a reference to the other class (e.g. `SpaceRocks --> GameState`). |
| `..>` | Dependency | The class uses the other briefly, such as creating it or passing it around (e.g. `EntityFactory ..> Asteroid`). |
| `"1"` | Multiplicity: one | Exactly one instance on that side of the relationship. |
| `"*"` | Multiplicity: many | Zero or more instances on that side of the relationship. |
| `: label` | Relationship label | Plain-text description of the relationship; doesn't change its meaning. |

</details>

## Game State Diagram

a visual representation of the state pattern used via GameContext

```mermaid
stateDiagram-v2
    direction LR

    state "TitleState" as Title
    state "ControlsState (how to play)" as Controls
    state "PlayState" as Play
    state "PauseState" as Pause
    state "GameOverState" as GameOver

    [*] --> Title : game launches
    Title --> Play : Enter
    Title --> Controls : C
    Controls --> Title : Esc or Enter
    Title --> [*] : Esc quits

    Play --> Pause : Esc
    Pause --> Play : Esc
    Play --> GameOver : player dies

    GameOver --> Play : R starts a new game
    GameOver --> Title : Enter
    GameOver --> [*] : Esc quits

    note right of Pause
        holds the same PlayState it paused,
        so Esc resumes that game instead of
        starting a new one
    end note
```
<details>

<summary><h2>Legend For Game State Diagram</h2></summary>

- Solid Arrows: indicates the states that are reachable from any given state (1 way)

- Dotted Lines: used to signify additional context for a specific state

- Text on the Arrows: indicates the key/action required to make a change from one state to another

- Solid Circle: The game lauching/program being run

- Hollow Circle with Dot: The game ending/program terminating
</details>

## Design Patterns

This project utilizes 5 design patterns, 1 of which is used twice. Another design pattern, the observer pattern is utilized as KeyListener in the Swing window, which does count as a design pattern, but since this comes included in Swing, I will not inlcude that in consideration since I did not write the pattern, I just used it. The design patters are as follows:

- State - GameState

- Factory - EntityFactory

- Strategy (#1) - Firing Strategy

- Strategy (#2) - PowerEffect

- Template - update() and Entity hooks

- Builder - Entity.Builder

### State

- GameState is the interface for this pattern, TitleState, GameOverState, PlayState, and PauseState, and ControlsState implement the interface. GameState takes a GameContext object in (which SpaceRocks implements). Each state is responsible for its own update(), draw(), and keyboard input. these states switch themselves using GameContext.setState() 

### Factory

- we really just need 1 factory for this entire program to handle all the entites. Introduce: EntityFactory (ooh, ahh). PlayState will ask Spawner, which will ask the factory for kind of everything. bullets? handled. enemies? you know it. powerups? have you not been listening to me? this ensures that all the spawn logic will be handled in one place which is nice. PlayState utilizes an instance of Spawner, which asks for enemies and powerups, and then feeds them to playstate using lists.

### Strategy #1 and Strategy #2

- the player's firing logic is the first strategy pattern. the FireStrategy interface has one method called fire(Entity, EntityFactory), the singleshot class spawns one bullet that shoots straight ahead, and triple shot spawns 3 with headings defined by the dev logs. Player.tryShoot() and Ufo.shootAt() both call shoot(factory) and then the firing strategy decides what bullets to spawn. this strategy is swappable at runtime

- PowerEffect is the second strategy interface, it has 2 methods, apply(Entity e), which is whatever the powerup actually does to the player, and getColor() which returns the color of the effect to the entity with it. each PowerUp holds a PowerEffect that gets passed into its constructor, and EntityFactory.createPowerUp(effect) hands it through, so the PowerUp itself doesn't care what kind of powerup it is. each us of a powerup is the same PowerUp class with a different PowerEffect plugged in.

### Template

- PlayState.update() is the fixed algorithm, it runs once per frame, and the hook methods in Entity are the steps that each subclass fills in to complete the algorithm. there is a fixed order for the template which is as follows:

- Steering

- Movement and acting for every entity

- player.update()

- collisions

- game over

- survival point

- dead entities

the hooks are

- willWrap()

- update()

- takehit()

- canBeHit()

- getPoints()

- breakApart()

- fireAt()

- refreshTint

### Builder

- Entity.Builder was created from the need to not have 9000 constructors for entity based on every circumstance, the Entity constructor takes in a builder instead of the builder having a build method, and then the constructor reads the builders fields. this builder controls position, speed, heading, spin, hitbox radius, sprite, size, and the launching of enemies. otherwise very classic builder pattern, clean, effective, neato.

<details>
<summary><h2>Dev log 1 (9/29): Progress So Far </h2></summary>


Do I want to write documentation? no. not really. should I because I dont know what the specifications of the final project will be? probably

### RunTest.java

This is the class I'm going to be using to just play the game out of a window in my computer. Just run this file in your ide and the game should (eventually) compile and run. this will probably be the catch all for specific method testing too, so this might be added to the gitignore in future commits.

### Let's talk about GamePanel

- Okay so GamePanel has got this import called javax.swing.Jpanel and then GamePanel goes on to extend it. what exactly does this do? this is swings blank component. something that can draw itself and receive input. this is what handles drawing the screen and receiving keyboard input

- JFrame is what holds the window, the title bar, and close buttons, its essentially a picture frame. everything gets drawn onto the Jpanel

- GamePanel also implements KeyListener, which essentially makes it liable to provide the method calls for all keyboard events (The import messages were very red and angry about this). but this does let the panel directly receive keyboard input

- final ints declare the size of the window. do I eventually maybe want the window to be resizeable? maybe. i dont know. its early in the process.

#### Constructor

- this.game = game stores the SpaceRocks reference passed in by GameWindow's constructor
- sets the preferred size od the window, the background
- double buffering to prevent screen flicker
- focusable to recognize key strokes, key listener to listen for them

#### paintComponent

- super.paintComponent just paints the background black, game.draw is a method within SpaceRocks itself that has yet to be defined. that method will eventually handle drawing the current state

#### Overrides on KeyEvents

- needed for the window to recognize key events itself

### GameWindow (The Picture Frame)

- This here is the class that takes the JFrame, packs the frame with the GamePanel object for the SpaceRocks game itself. the SpaceRocks game of course, is sent in as a this object from SpaceRocks' constructor when it initializes the GameWindow

- Title is currently "Space Rocks", when you close the window the program terminates, and right now resizeable is false because of our fixed width/height from before

- setLocationRelativeTo(null) centers the window on your screen, i dont know a whole lot about this, just that if you set the parameter to null it centers, requestFocusInWindow() tabs you into the window

- getPanel() returns the panel currently inside the frame, this is useful because the frame itself has very little we are actually going to be interacting with

### SpaceRocks (The Father Class in which Everything Runs)

- Okay so eventually there will be more methods and whatever in here, I wrote this class out so that you can run SpaceRocksTest and a window will pop up by making a SpaceRocks Object

- one interesting consideration here is that currently, this window runs at ~60fps. right now your computer will, 60 times per second, paint the screen black. whatever, what's important is that there is a timer and on a schedule that timer executes commands

- draw() is empty, you need gamestates to change that and I dont, once there are gamestates youll be able to update

- keyPressed and keyReleased: these are for gamePanel, because game calls keyPressed and keyReleased they need to be defined here.

### Import Notes

- Swing: this is the guy that gives you JFrame and Jpanel. these are responsible for the window you see pop up on your computer

- awt.event.KeyEvent and awt.event.KeyListener. game panel implements these interfaces to recognize key strokes

- awt.Color is really just used for setBackground in GamePanel. lets not be too hasty though and say this wont be used at all, im sure we'll get use out of it

- awt.Graphics, awt.Graphics2D, awt.Dimension: these are all in some way about handling the window, a dimension is essentially a tuple if youre familiar with python, and the graphics packages get used in paintComponent/draw

#### One last thing then I'm done, promise

- I know we were talking about OpenGL for this, as you may have noticed, this does not use JOGL, this uses stuff out of the awt and swing libraries. can we change this? yes. should we make that decision soon? also yes. this is just like the "most basic" java window when I first opened up the google and asked it how I might go about doing this. it seems entirely possible to do the whole game using these imports but I dont have the knowledge about these libraries yet to fully realize what these are and aren't capable of

</details>

<details>
<summary><h2>Dev Log 2 (10/6): A Ship that Flies Around Your Screen</h2></summary>


Lord, okay. I've spent the better part of 16 hours coding past what we were at last time and I made some fun things, but I simply cannot stand writing documentation. It is currently 2:06am, so let's knock this out before I realize I am writing this

### New to the Family: States

You know how in my last dev log I was talking a little bit about game states? well here they are, lets start with GameState

#### GameState

GameState exists as an interface. really, it exists to give all other state classes 4 methods that they must override: update, draw, keypressed, and keyreleased.

- Update will do all of the calculations for all of the objects that will eventually move, like the player

- Draw is what will physically be drawn to our very good friend Jframe

- keyPressed will turn into the switch case for what keys are being pressed, where we then change the value of booleans that appear in update

- keyReleased will basically just act as the event to change aforementioned booleans back to false.

Lets look at TitleState now

- Constructor: just takes the parent game in so it knows what it's attatched to

- Update: no objects to be rendered in here yet, unless we want to get fancy and make a title animation or something, this is empty for the time being

- Draw: you may notice the parameter is a Graphics2D object, this is our paintbrush (its really a very complicated object that I'm a little scared of but shut up) and brother, we are vincent van gogh. using our boy, g, we draw 2 pieces of text onto the title screen. we do this by using a font called Hyperspace, how do you implement that? im glad you ask

### The Fonts Class

Who says you need to finish the last section to start a new one? nobody? sick

you may notice we import font here, Fonts is essentially a helper class that just allows us to load in our own fonts as static variables

This is where Hyperspace ended up, the actual font file is in /resources/fonts but we load it in here

The load method just calls the static Font method createFont which does most of the heavy lifting, and we take the file in as an InputStream. TRUETYPE_FONT allows us to take in a font file with outlines, which Hyperspace does. otherwise if we catch any errors, we just load the default Monospaced font in instead. its safe, and it works

### Back to Business

keyReleased: empty, subject to change if we want a more cohesive title screen/menu

keyPressed: only looks for the enter key, and when its found it sets the gamestate to PlayState

#### PlayState: the bread and butter

You may notice this also takes in the game, this will be a constant trend, the state is bound to the game. more importantly, all of our little critters, including the player, the enemies, and the powerups will exist in here, not the game.

The booleans here are up, left, right, there will eventually be one for the shooting but I haven't got to that yet. I figured the dev log would be more important. our KeyEvent methods will set these booleans to true when their respective key events happen. Notice these methods are constantly being run all the way from the addKeyListener(this) in GamePanel's constructor, so you never have to call these anywhere

Right now we also just have a player in here, this is what you control in-game, it would probably be smart to put a couple factory classes in here for making enemies and powerups and whatnot, but thats later. What is a player? oh fuck is he gonna do the thing where he interrupts the section aga-

### Player Class

wait? doesn't player inherit from Entity?

### Entity Class: the ACTUAL Bread and butter

man, where do I even begin? I did this one in an all nighter on my own volition and this is where the spaghetti code really comes into play. It's just a class in development before we really know the full scope of all the entity decisions, and then i fear it still might be a work in progress until like 80% into this whole shebang. whatever

Lets sit down and make some general assumptions about what an entity needs in a game:

- Probably needs to keep track of its position for gamepanel

- probably needs to know how its speed on the screen for when the game updates

- probably needs to know if its alive

- probably needs a hitbox, and probably needs a sprite to show on the screen

### Hitbox? Sprite?

These fellas came into existence when I was driving on the 36 back from work, thinking about geometry dash hitboxes (I'm sick in the head like that), and decided we should probably do this too.

#### HitBox

For the time being, all hitboxes are circles. I figured it would be the most accomodating shape for all the enemies. this can most definitely change if we would like it to. 

- HitBox holds onto Entity like GameState holds onto SpaceRocks. any HitBox object will also need a radius because it's a circle

- getRadius is really just a helper method for intersects

- intersects: takes in another hitbox, subtracts their x and y position, and then compares that distance to the sum of the two radii. this is a euclidean inequality so everything is squared. if the distance is greater than the radii, then it returns false, otherwise they are touching and so they do intersect

#### Sprite

Sprite suffers from the fact that we're taking in an image, the responsibility falls on him to do the heavy lifting. we believe in you Sprite

- We first make a cache for O(1) access to pixels in the image we are taking in for a sprite, we take the image in as a BufferedImage object, and we grab the dimensions of how big we want our sprite to be.

- we must load this BufferedImage, again, we load it in as an InputStream object, and then read it in using ImageIO to read the pixels. this is the full size image in /resources/sprites. everything else here is just error handling

- draw: have you ever heard of an Affine transform? no? thats okay, i forgive you. an affine transform is essentially a whole bunch of linear algebra that preserves the straightness and parallelness of lines in an image when you do something like rotate around (which is what our player is going to be doing). java conveniently has a class to handle this and it is compatible with Graphics2D, what a score. so we grab the transform object from our g object (the paintbrush), translate and rotate it, draw it, and then we set the transform on the old state to update it. all this does is really draw an image of our size prefernce to a certain angle while preserving what the image looks like

### Where were we? Oh, Entity

okay so from those generalizations we made above, we have

- x,y position, theta as heading

- velocity for x, y, theta dx, dy, dtheta

- alive boolean

- hitbox and sprite

You may notice theres a couple of constructors here. we should be doing this here, and probably to a larger extent than I've already done. I really have just built out this class to make the player be able to show up on the screen for right now. 

- First constructor: no arguments, centers the entity on the center of the screen, sets its velocities to 0 and the angle heading to 0. its hitbox has a radius of 1 for right now, i can tell you right now thats probably going to be too small, but it works for now. this also just loads in the player sprite with a width of 30x30 here. what's neat about this one is you can just call this with no arguments and it will just pop out the player object, which made calling super() in Player easier.

- Second constructor: specifies position, heading, x, y, and theta velocities, the radius for the hitbox, and the path to the sprite image. this will maybe the class we do a builder pattern on. i dont really know the specs of the project but if its required.

- update: velocities get added to position and heading, calls a function called wrap(), if youre looking at version history, you will notice the "wrap is gonna be problematic for bullet" comment and i actually fixed this so dont even worry about it

- wrap(): calls the willwrap method on the entity object. this is an abstract method defined by inherited classes. player does wrap, bullets might not, maybe powerups wont either. still open to speculation. otherwise this method just acts as a "go in one side, come out the other" position adjustment on the screen.

- collidesWith(Entity other): returns whether or not hitboxes of two entities are colliding, this will be required for entity death later on.

- Otherwise, entity just has a whole bunch of get functions for position and whatnot

- Oh, and kill, that sets alive to false, this will eventually be used to stop drawing the objects when they die, alse for gamestate stuff

### Where does that bring us back to? Player?

- First we define some variables that will need tweaking at some point, turn speed is in radians/frame^2, thrust is in pixels/frame^2, and friction is an exponential decline function. this means TURN_SPEED, THRUST, and FRICTION are all acceleration values in some way. an important note here is that currently there is no cap on speed in any way, and we may want to fix that 

- writing the Entity constructors in a cool enough way allows us to just super the constructors for the most part

- we also have to define all of the movement methods that we will use in PlayState's update method. remember the booleans? anyways those ones are

- rotateLeft: subtracts turn speed from theta

- rotateRight: adds turn speed to theta

- thrust: adds speed to dx and dy in proportion to direction using sin and cosine

- update: friction is multiplied to the speed of the object to eventually slow it down. it then calls super.update() which adds the speed to the position.

- draw: draws only the sprite

- willWrap: true for the player because we wanna fly around freely in the game window

### Back to PlayState for the final time

Look at us, we've made it so far. we're almost done, prommy.

- the update here calls the player object's movement function based on the booleans that are set true during keyevents, and then calls player's update

- the draw just defaults back to the players draw which puts the sprite on the screen

- the rest are keyevents, w for thurst, a for left, d for right. classic wasd for the win. I'm thinking spacebar for shoot but thats a problem for another day. 

It is important to note that there is no implementation for a pause state, or a game over state yet. a pause state will hold an instance of the playstate so you can resume when you unpause, and we're gonna have to define player death and everything before we even get to a game over. theres definitely still much work to be done on this. we persist nonetheless.

Now running RunTest.java in your ide should pop out a window that you can pilot a little ship around. isnt that exciting? quite a bit more work than anticipated to reach such an early milestone, but such is life.

okay and that should bring us up to speed. until next time.


</details>

<details>
<summary><h2>Dev Log 3 (11/27): Nyquil and Spite</h2></summary>


Sam, Sam you had all semester to work on this! why isnt this more complete by now? you're gonna have to do this in a whole day now entirely dedicated to making this program work and run by Monday, thats simply irresponsible!

Yeah, man. That's not lost on me, but really if we want to split hairs, WE had all semester to work on this, and this will be done in a bout of spite, not motivation. As of right now, 12:40pm on that day of our lord November 27th 2026 I am very hungover, very sick, and very delirious off of the special nasal decongestants that you can only buy in Mexico and Nyquil. I was gonna lose the day anyways, so I might as well spend it in a development environment. whatever.

### Todo List

- All of it

### Okay, now that we have that cleared up, all the decisions we need to make to do this

#### Asteroids, UFOs, and the player need powerups, here are a couple interesting ones 

no subclasses, strategy pattern

- asteroids/UFOs/player generally should break apart/die on 1 hit, but the first powerup will make it so that any dude with this effect (and all of its children if they exist) will take 2 hits. we can call this shield (enemies can spawn with)

- the second powerup will make the enemies faster and thus harder to hit, seems interesting enough (this will only ever be applied to enemies, not the player) (enemies can spawn with, will not drop on field)

- Ufo's will shoot at you on occasion, and you will shoot back. introducing: triple shot. one bullet straight ahead, the other 2 20-30 degrees plus or minus the heading of the entity that fired, ufo is gonna have to rotate its heading to aim at the player anyways so this seems easy enough to implment (enemies can spawn with)

- a powerup that when something touches it, moves it to a random place on the screen while keeping its heading and velocity, does teleport do anything practical for you or enemies? no. its really just designed for chaos. its important to note that when this gets implemented, that nothing will be able to spawn with this.

most powerups will also drop randomly in the game space at random intervals between 20 seconds and a minute, every entity is liable to pick up whatever. asterioids can pick up a triple shot but wont use it, its more of an inconvenience to you than a benefit to it. im gonna default on the null sprite until I bust out MSPaint to make some new sprites. entities should change color when they have a powerup, this is going to be done by just replacing the sprite on the entity with a different color, blue for shield, red for triple shot, green for extra speed, teleport wont change a color because it's instant and not continuous

#### Points System (only applied to player)

- 100 for defeating a big asteroid

- 50 for defeating a child asteroid

- 200 for defeating a UFO

- 20 for picking up a powerup

- 1 point per second for surviving

#### Enemy Spawns

- asteroids only for the first 20 seconds, then UFOs will get the chance to spawn at a 50% rate

- gonna aim for 2-5 enemies on the screen for the first 2 minutes and then every 30 seconds after that, add 1 to the upper and lower bounds of that number

- powerups will start spawning after the first 10 seconds after playstate is entered

pause will interrupt all of these timers so you dont run the risk of pausing the game to go do something and then immediately getting absolutely flooded with shit when you unpause

#### Keys

- wad (not wasd) for player controls (already implemented)

- enter to go into the game from the opening screen

- escape to pause the game from playstate

- space to shoot

- r to restart the game immediately after dying in gameoverstate

- enter to reenter the opening screen from game over

- maybe an easter egg keycode if I've got the time, undecided

#### Misc considerations

- we've got 9000 constructors for entity right now so im gonna implement a builder pattern for entity to clean things up, player will most likely have a hardcoded setup. the strategy/decorator pattern for powerups is a final decision unless I start coding that and its hell

- any decision I make in this code that was not referenced here can be considered final

- a bullet should be in some way tied to the entity that fired it, no bullet will be able to kill its owner

- screen size is not gonna be changeable, im not messing with that

- 60fps only

- i'll clean up the title screen, but no animations

- hitboxes will remain circles, a little bit less in diameter than the actual sprite

- asteroids will split into 2 children when shot, those 2 children will be given the same speed and headings 45 degrees above and below the heading of the parent asteroid. children asteroids will not break apart into more children

- that should cover it

</details>

<details>
<summary><h2>Dev Log 4 (11/28): A Finished Game (kinda)</h2></summary>

Dang, it's really almost done, I honestly never thought that I would see the day where this project wasn't looming over my head. I still have a couple hours of work to do on this before it's something I'm confident to turn in. But for the sake of the argument, the game itself is done. I still need to write the rest of my tests and finish the readme after this, so t-minus however long that takes.

In terms of progress, the last time we talked was more or less 2/3 of the finished product ago, does that mean anything? not really. I wrote most of this to keep myself up to date, and also the last time we talked was yesterday. I probably cant go method by method like the last couple of times, but I'm just gonna dump a whole bunch of information on you and you're gonna have to be really nice about it. Ready? No?

### The Aforementioned Information Dump

Where do I even start? the last time we were talking was pre-shooting. from a code standpoint theres no longer an individual file we can start from, Let me just retrace my steps

### Entity Builder, Icon Change

Coming back into this I remembered I was nilly dilly writing 9000 constructors at any given moment for entity, so I figured a builder class was probably due to make my life easier before we started on bullets. Entity got a builder, and with it methods to set its position, heading, velocity, rotation, hitbox, sprite, and size. theres also a method called launch which is the only weird one, it just sets the enemy velocity in a certain direction using some trig. we use this to construct any entity that isn't the player that needs to move because they'll never slow down. Pretty simple builder, nothing too crazy. All of the respective super calls, tests, and factory got updated accordingly, entityfactory gets a method called enemyBuilder which returns a builder loaded with a sprite and a random launch and a static variable called speed in the enemy class

I also changed the logo on the swing window to the sprite for the asteroid with a black background, that involves a method called makeIcon in gamewindow that draws a rectangle and the sprite as a buffered image and feeds it to the window. neat

### Sprite Changes 

I rewrote sprite because I was taking a 1280x1800 file and squishing it down to fit into a 600x800 window like an absolute fool. I rewrote sprite to consider that PNGs have a transparent border that we dont need. Sprite now crops the extra off around the sprite, and then its size can then be defined as the length we want the longest side to be. each image is now shrunk once using pixel averaging instead of every time that it was being drawn, and then get stored in a cache for fast access. Each class that has a sprite then gets a static varable saying that preference

### Hitbox Stuff (that's what the commit says)

I decided to keep all the hitboxes as circles, it honestly wouldn't have been much harder for all the hitboxes to be custom, it just would have been a little tediuous. All of our dudes are also vaguely circle shaped, so something like a circle with 80% of the scale of the sprite works decent in pretty much every scenario. this isn't a competitive shooter, i'm not gonna treat it like one. I also wrote a method to show the hitboxes on the screen for debugging purposes, thats still in there if you want to take a peek

also looking in here I added the game quit methods, pretty simple

### Shooting (where it starts to actually get real)

Okay unfortunately this has taken a little bit longer to do than I originally wanted between work, thanksgiving events, and general lack of motivation but I still want to explain everything here, so bullet points it is from now on, i figure thats apt talking about bullets

- Bullet has on owner, bullet cannot hurt this owner

- the bullet has a speed of 10 pixels/frame plus the speed of the entity that fired it, that way no entity can immediately outrun its own projectile

- bullets have a lifetime, 60 frames (1 second), after that the bullet gets killed (despawned), bullets will also die the moment they leave the screen since they dont wrap. the objective here was to keep as little objects as possible on the screen at one time as to not lag anything

- bullets will always be spwaned in at the front edge of the entity that fired them

- EntityFactory got a method called create bullet, a factory is the only object that can spawn them in

### Strategy Pattern for Firing

- FireStrategy is an interface with 1 method called fire(shooter,factory) which returns a list of bullets

- single shot is the first and default strategy, it shoots 1 bullet straight ahead of the entity with the 10px/frame+speed logic metioned above

- Triple shot makes 3 bullets, 1 straight ahead, and 2 more 25 degrees away from the heading in each direction. spread can be controlled by SPREAD

- both the player and Ufo will use these, so each entity gets set a default strategy, the difference with Asteroid is that the guy just doesn't use it

### Back to Shooting

- Player has a variable called FIRE_DELAY which is set default to 15 frames, meaning if you hold down the spacebar, the ship will fire 4x/second. a method called tryShoot handles this, and if the cooldown is not over, it returns List.of(), if the cooldown has been reached, it returns a list of the bullet being fired

- there is a list called spawned, this handles the fact that you cant just add to entities while looping over the entities in update(), spawned gets filled with all the new objects that are created, and then dumps it in to entities at the end of update so everything shows up on the next frame

- removeIf() is the method that handles which entities should be despawned, this got added here for bullet despawns, but really this logic is applicable for all entity death

### Collisions and the Game Over State

- Entity gets 2 more template strategy methods called takeHit() and canBeHit()

- takeHit in entity just kills by default, but later in this process, the logic was updated to accomodate for the shield so that if you have one, takeHit will remove your shield. theres a period of invulnerability for player after the shield is removed but we'll get into that later

- canBeHit() is set false by default, you're probably thinking that that seems counterintuitive, but player and enemy override this to return true, but powerups wont be able to be hit and so they just resort to that default logic

- checkCollisions (I spelled it wrong in the files i think but its called correctly) handles bullet collisons and crashes between 2 entities

- for bullet, a valid collision is when a bullet touches the first thing that can be hit and isn't the bullets owner. player is checked first here because your guy isn't in entities

- for crashes, both the enemy and player get damaged/killed

Game Over: 

- if the player is dead after a valid collision, playstate switches to gameoverstate, passes the score accumulated, and returns early since running the rest of the logic at that point is useless

- game over state is technically finished in the next commit, so I'll talk more after I finish this section

Oh right, enemy spawning also got added in this commit

- theres a method called enemyBuilder, that returns an Entity.Builder for an enemy that utilizes a random boolean to spawn it on one of the edges of the screen. this got added here for testing because otherwise the enemies would spawn right on you and the game would end after one frame

### Game Over and Pause States

- Fonts got a cool new method called drawCentered which essentially helps out in creating any menu screen after this point. theres an import called FontMetrics that measures the width of a string, and then centers it horizontally on the screen using that value

- GameOverState got fleshed out, drawCentered helps out with the GAME OVER, and then all of the controls for the menu, R starts a new game from the game over screen, escape terminates the program, and enter sends you back to the home menu/title screen

#### PauseState

- pause state takes the instance of the game you're playing in its constructor, draws it first, and then overlays a transparent black square over the game along with the text for paused, and the key prompt to return to the game

- pressing escape will just send you back to your in-progress game, I will say this was easier in practice than I thought it would be which I'm grateful for

- PauseState also forwards keyReleased to the paused game, this handles the case where you pause while thrusting and then release the w key, but the ship would keep thrusting when you resume because it never got the memo

- all the timers also stop in PauseState, update() never calls the PlayState's update(), so all of that logic gets suspended essentially by doing nothing

- the easter egg exists on this screen, that's all I really care to mention here. dig through the code and you'll see what I'm talking about

### Asteroid Splitting and Scoring

- entity gets two more methods/hooks. getPoints() (0 by default) and breakApart(factory) which does nothing by default but handles the asteroids breaking into smaller pieces

- breakApart(): a big asteroid overrides this and then returns two children from the EntityFactory, giving them headings 45 degrees on either side of the parent asteroids heading, this is controlled via SPLIT_ANGLE, speed is preserved, and the size of the child asteroids is half that of the parent. 

- important note that ANY death will split an asteroid, including crashes. Ufo's can theoretically break apart an asteroid with their bullets, but thats left to random chance and happens very rarely

- Points system: all of the point values from the last dev log hold. in practice, only the player's bullets have the capability to add to the score by checking !target.isAlive() meaning breaking a shield wont add any points, and Ufo bullet collisions dont do anything either

- crahing into something does not give you any score, being a martyr is honorable, but the assumption is you didn't want to crash in the first place and so that isn't rewarded

- you may notice that playstate holds a frames counter in a integer which seems like it could overflow. I did the calculations and that only happens if you run the program for a year and change, and i'll patch that when you show me that it's possible

- the update order got changed for playstate, dead entities are rmoved before the new ones are added, so a newly made asteroid child cannot get swept up with a dead parent asteroid

- The score now appears in the upper left corner of the screen, nothing too fancy, just more of what we've been seeing in terms of text

### Spawning and Difficulty Scaling (Bread and Butter)

- I added a new class called spawner, this can be seen through the view that it essentially formats all the methods and factory stuff to introduce enemies and powerups onto the play field. every time playstate calls its update method, it calls spawner.update, and spawner hands back to the game what it needs.

Logic:

- 2-5 enemies spawn at the start of the first two minutes, then +1 to both bounds every thirty seconds without an upper limit

- if the amount of enemies on the window are below the minimum, it spawns new enemies every 2-4 seconds until the quota is reached. no enemies will spawn when the maximum amount of enemies are on the field

- Child asteroids do count towards the limit, this doesn't break anything but the observant among us might realize that this could be exploited. for the sake of the argument I assumed that nobody is trying to minmax my school project and moved on

- Ufo logic is based on a start timer and a chance. we dont want all the enemies to be either of any enemy, so we spawn all asteroids in at the beginning, and then after that point, the ufo has a 50% chance to spawn while an asteroid takes the other 50%

- enemies will never be spawned within 150 pixels of the player, if one might be, it gets 10 chances to pick a new location, this is just a minor difficulty thing that tries to make the game more fair, we dont want you to die for just existing

- the entityfactory random and the spawner random are the same random, therefore one random seed controls the whole game. this really means nothing except for the fact that we can use this for tests

### UFO Aiming and Shooting

- Entity gets a new hook called fireAt, it returns nothing on default, but playstate does call it on every entity on every frame. only ufo will override it, but theoretically if you wanted to make asteroids do something with it, you could.

- ufo counts anywhere from 1.5 to 3 seconds and then shoots, it aims through its firing strategy (single or triple) using Math.atan2. this gives the angle from the ufo to the player, and then we tack on a random error of up to 10 degrees dictated by AIM_ERROR onto that value. we want our UFOs to feel like they know what theyre doing, but not too much

- UFO's are also now drawn upright all the time, this makes their theta value their effective crosshair, they were spinning when they aimed, which was funny, but not something I wanted in the final product

- everything that the Ufo's do goes through spawned as well

### Power-Ups

- PowerEffect (the interface) got a little bit of an update, apply now uses Entity instad of Player, it also gets a method called getColor() which is a decision I haven't mentioned yet. I said I was going to redraw all the specific sprites in each color and that was a lie. you can tint them using code because all the sprites are white by default anyways

- Sprite.setTint() multiplies every pixel by the color, white stays white, and black stays black

- I use bitshifts here because every pixel is an integery holding 4 bytes of information, if we pull each individual byte out we can edit each, and then pack them all back together

- when you stack power effects, colors are in a priority queue, shield will get shown over triple shot will get shown over speed. 

- ShieldEffect: blue, absorbs a hit, takeHit() will always look to take away a shield first, children asteroid will get shields too, even after the shield is removed on the parent asteroid. I used boolean to keep track of that information of if an asteroid had a shield

- SpeedEffect: green, gives enemies a multipication of speed of 1.5 called BOOST. this powerup will not spawn natively in the window because player and enemies use different movement systems. children are fast too

- TripleShotEffect: Red, sets firestrategy to tripleshot, these two strategy patterns work together here

- TeleportEffect: purple, moves whoever touches the powerup to a random spot, this does not change entity color, nor can enemies spawn with this because it is not an effect that is continuous

- powerups are spawned by the spawner class, and appear every 20-60 seconds, doPower(Entity) applies the effect and uses the pickup, killing the object on the screen

- there is a grace period on the player when your shield breaks, you get one second to get your shit together, where your icon blinks. this allows the shield to actually be a shield, because if you crash into an enemy for more than 1 frame, which is almost always, then the shield is just a glorified aura. Enemies do not get a grace period because fuck em

### Polishing Stuff

- I added a controls screen, but thats just a game state and a wall of text, pretty shrimple, some new key commands to move between states. a lot of the same, SHOW_HITBOXES got turned to false, runtest got updated mildly, and some stale comments got removed

- in testing, triple shot as a permanent power up was crazy overpowered, so theres a timer dictated by TRIPLE_SHOT_FRAMES that lasts 30 seconds, theres a box of text that appears below score to show how many seconds you have left using a methoc called getTripleShotSeconds, and then after it expires, you get a new singleshot firing strategy

- One more thing, and then I am done. my dad told me it would be neat to have a little flame appear at the back of the sprite like in OG asteroids, and that seemed simple enough. WRONG! the correct code I would have had to change for that one was really convoluted and odd because the sprite would resize and move around the screen so here's the fix I came to in order to implement that:

- dont resize the sprite, but in a jank way

- how do we do that? glad you asked, the crop measures the long edge of the sprite, so we just abuse that, not as a bug, but as a feature lol. if you add 1 black pixel, which for all intents and purposes is invisible always to the sprite without the flame, and then resize the radius with the entity builder, the two sprites are the exact same size, then you can just use a boolean to figure out which sprite to draw based on your key presses. that makes it so that the sprite stays consistently sized the entire time. bingo.

### And That's All Folks

- the next time you see me will be in the code interview


</details>