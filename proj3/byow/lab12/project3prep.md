# Project 3 Prep

**For tessellating hexagons, one of the hardest parts is figuring out where to place each hexagon/how to easily place hexagons on screen in an algorithmic way.
After looking at your own implementation, consider the implementation provided near the end of the lab.
How did your implementation differ from the given one? What lessons can be learned from it?**

Answer: My implementation uses the bottom-left corner of a hexagon's bottom row as
its anchor. Two pure helper methods, `hexRowWidth` and `hexRowOffset`, compute the
width and left offset of each row by mirroring the row index for the upper half.
`addRow` draws one row, `addHexagon` assembles the `2s` rows, `addHexagonColumn`
stacks hexagons vertically, and `addHexagonWorld` places the five columns in the
3-4-5-4-3 pattern.

Compared with a center-based or neighbor-offset approach such as the one shown in
the staff demo, my version does more of the geometry per row and uses a corner
anchor instead of a center. The main lesson is that tessellation only becomes easy
after the single-hexagon primitive is correct. Once that is true, the placement
rules are simple: hexagons in the same column differ by `2s` in `y`, and adjacent
columns are offset by `(2s - 1, s)`. Putting those rules in small helper methods
makes the code much easier to reason about and debug than one large nested loop.

-----

**Can you think of an analogy between the process of tessellating hexagons and randomly generating a world using rooms and hallways?
What is the hexagon and what is the tesselation on the Project 3 side?**

Answer: The hexagon is analogous to a single room, or more generally to one
generated world unit such as a room plus its walls. The tessellation is analogous
to the world-layout algorithm that decides where rooms go and how they are
connected by hallways.

Both tasks follow the same process: first build and verify one local primitive,
then define placement rules so that copies do not overlap, and finally compose the
small units into a larger structure using helper methods.

-----

**If you were to start working on world generation, what kind of method would you think of writing first? 
Think back to the lab and the process used to eventually get to tessellating hexagons.**

Answer: I would start with the smallest drawing primitive that has a clear
contract, such as `addRoom(world, Position p, int width, int height)`, which fills
a rectangular floor and optionally draws its walls. That is the analogue of
`addRow` / `addHexagon` in this lab.

Once that primitive is tested, I can build higher-level methods such as
`placeRooms` and `connectRoomsWithHallways` on top of it. Starting from the
primitive keeps each bug local and avoids a giant loop that mixes room placement,
hallway carving, and randomness.

-----

**What distinguishes a hallway from a room? How are they similar?**

Answer: Both are connected regions of walkable floor tiles, and both normally need
walls around them. They are both part of the world's connectivity.

The difference is shape and role: a room is a larger two-dimensional area where
the player can move in both `x` and `y`, while a hallway is a long, thin corridor
(usually one or two tiles wide) whose main purpose is to connect rooms. In code, a
hallway is essentially a very thin room, and a room can be viewed as a very wide
hallway, so the two can often share the same rectangle-drawing helper.
