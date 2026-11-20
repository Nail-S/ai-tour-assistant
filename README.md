# Travel Route Planner — Multi-Agent Learning Project

This is an educational project demonstrating a multi-agent application that solves the task of planning travel itineraries. Multiple agents collaborate to build an optimal travel route based on user preferences, constraints, and available points of interest.

The main goal is to explore multi-agent architectures and agent collaboration patterns, not to provide a production-ready service.

### Reference Documentation

### Guides

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the
parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

