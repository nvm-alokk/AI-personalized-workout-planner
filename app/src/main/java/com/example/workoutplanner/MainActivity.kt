package com.example.workoutplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

// --- Theme Colors ---
val FitnessGreen = Color(0xFF1DB954)
val DarkBackground = Color(0xFF121212)
val CardBackground = Color(0xFF1E1E1E)

// --- Data Models ---
data class Exercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val description: String
)

data class WorkoutDay(
    val id: String,
    val day: String,
    val title: String,
    val icon: ImageVector,
    val exercises: List<Exercise>
)

val WEEKLY_PLAN = listOf(
    WorkoutDay("1", "Monday", "Chest & Triceps", Icons.Default.FitnessCenter, listOf(
        Exercise("Push Ups", 3, "15-20", "Standard push ups for chest and triceps."),
        Exercise("Bench Press", 4, "8-12", "Compound movement for overall chest development."),
        Exercise("Tricep Dips", 3, "12", "Bodyweight exercise for tricep strength.")
    )),
    WorkoutDay("2", "Tuesday", "Cardio", Icons.Default.DirectionsRun, listOf(
        Exercise("Running", 1, "30 mins", "Moderate pace running for cardiovascular health."),
        Exercise("Jump Rope", 5, "2 mins", "High intensity interval jumping.")
    )),
    WorkoutDay("3", "Wednesday", "Back & Biceps", Icons.Default.FitnessCenter, listOf(
        Exercise("Pull Ups", 3, "8-10", "Great for back width and bicep strength."),
        Exercise("Dumbbell Rows", 3, "12 per arm", "Unilateral movement for back thickness."),
        Exercise("Bicep Curls", 3, "12-15", "Isolation exercise for biceps.")
    )),
    WorkoutDay("4", "Thursday", "Rest", Icons.Default.SelfImprovement, emptyList()),
    WorkoutDay("5", "Friday", "Legs", Icons.Default.DirectionsWalk, listOf(
        Exercise("Squats", 4, "10-12", "The king of leg exercises."),
        Exercise("Lunges", 3, "12 per leg", "Great for balance and leg definition.")
    )),
    WorkoutDay("6", "Saturday", "Core", Icons.Default.Bolt, listOf(
        Exercise("Plank", 3, "60 secs", "Core stability and endurance."),
        Exercise("Leg Raises", 3, "15", "Targeting lower abdominals.")
    )),
    WorkoutDay("7", "Sunday", "Active Recovery", Icons.Default.Favorite, listOf(
        Exercise("Yoga", 1, "20 mins", "Stretching and mobility work."),
        Exercise("Walking", 1, "45 mins", "Low intensity movement.")
    ))
)

// --- Main Activity ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WorkoutPlannerTheme {
                MainNavigation()
            }
        }
    }
}

@Composable
fun WorkoutPlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = FitnessGreen,
            background = DarkBackground,
            surface = CardBackground,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

// --- Navigation ---
@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("onboarding") { OnboardingScreen(navController) }
        composable("main") { MainScreen(navController) }
        composable("workout_detail/{dayId}") { backStackEntry ->
            val dayId = backStackEntry.arguments?.getString("dayId")
            val workout = WEEKLY_PLAN.find { it.id == dayId }
            workout?.let { WorkoutDetailScreen(it, navController) }
        }
    }
}

// --- Screens ---

@Composable
fun SplashScreen(navController: NavHostController) {
    LaunchedEffect(Unit) {
        delay(2000)
        navController.navigate("onboarding") {
            popUpTo("splash") { inclusive = true }
        }
    }
    Box(
        modifier = Modifier.fillMaxSize().background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(24.dp)).background(FitnessGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(48.dp), tint = DarkBackground)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("AI Personalized", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text("Workout Planner", color = FitnessGreen, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun OnboardingScreen(navController: NavHostController) {
    var age by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)
    ) {
        Text("Let's get to know you.", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
        Text("Tell us about your lifestyle to generate your plan.", color = Color.White.copy(alpha = 0.5f), fontSize = 16.sp)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = age, onValueChange = { age = it },
            label = { Text("Age") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FitnessGreen, focusedLabelColor = FitnessGreen)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = height, onValueChange = { height = it },
                label = { Text("Height (cm)") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FitnessGreen, focusedLabelColor = FitnessGreen)
            )
            OutlinedTextField(
                value = weight, onValueChange = { weight = it },
                label = { Text("Weight (kg)") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FitnessGreen, focusedLabelColor = FitnessGreen)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { navController.navigate("main") },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FitnessGreen)
        ) {
            Text("GENERATE MY WORKOUT PLAN", fontWeight = FontWeight.Black, color = DarkBackground)
        }
    }
}

@Composable
fun MainScreen(navController: NavHostController) {
    var selectedTab by remember { mutableStateOf("home") }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardBackground) {
                NavigationBarItem(
                    selected = selectedTab == "home",
                    onClick = { selectedTab = "home" },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = FitnessGreen, selectedTextColor = FitnessGreen)
                )
                NavigationBarItem(
                    selected = selectedTab == "progress",
                    onClick = { selectedTab = "progress" },
                    icon = { Icon(Icons.Default.BarChart, null) },
                    label = { Text("Progress") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = FitnessGreen, selectedTextColor = FitnessGreen)
                )
                NavigationBarItem(
                    selected = selectedTab == "profile",
                    onClick = { selectedTab = "profile" },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = FitnessGreen, selectedTextColor = FitnessGreen)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                "home" -> HomeScreen(navController)
                "progress" -> ProgressScreen()
                "profile" -> ProfileScreen()
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavHostController) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Your Plan", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Text("Week of March 15 - 21", color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(16.dp))
        }
        items(WEEKLY_PLAN) { workout ->
            WorkoutCard(workout) {
                navController.navigate("workout_detail/${workout.id}")
            }
        }
    }
}

@Composable
fun WorkoutCard(workout: WorkoutDay, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CardBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(FitnessGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(workout.icon, null, tint = FitnessGreen)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.day.uppercase(), color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(workout.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(alpha = 0.2f))
        }
    }
}

@Composable
fun WorkoutDetailScreen(workout: WorkoutDay, navController: NavHostController) {
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(workout.day.uppercase(), color = FitnessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(workout.title, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(workout.exercises) { exercise ->
                ExerciseCard(exercise)
            }
            if (workout.exercises.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("Rest day! Time to recover.", color = Color.White.copy(alpha = 0.5f), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(exercise.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Surface(color = FitnessGreen.copy(alpha = 0.2f), shape = CircleShape) {
                    Text("${exercise.sets} x ${exercise.reps}", color = FitnessGreen, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(exercise.description, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
        }
    }
}

@Composable
fun ProgressScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Your Progress", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(40.dp))

        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = 0.57f,
                modifier = Modifier.size(200.dp),
                color = FitnessGreen,
                strokeWidth = 12.dp,
                trackColor = Color.White.copy(alpha = 0.05f)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("57%", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                Text("WEEKLY GOAL", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        ProgressStatCard("Workouts Completed", "4 / 7", Icons.Default.EmojiEvents, FitnessGreen)
        Spacer(modifier = Modifier.height(16.dp))
        ProgressStatCard("Calories Burned", "1,240 kcal", Icons.Default.Whatshot, Color(0xFFFF5722))
    }
}

@Composable
fun ProgressStatCard(label: String, value: String, icon: ImageVector, color: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = CardBackground, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.05f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(label.uppercase(), color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("My Profile", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.size(120.dp).clip(CircleShape).background(FitnessGreen).padding(4.dp)) {
            // Placeholder for image
            Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(CardBackground))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Alex Johnson", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text("Member since Jan 2024", color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProfileStatItem("Weight", "72 kg", Modifier.weight(1f))
            ProfileStatItem("Height", "178 cm", Modifier.weight(1f))
            ProfileStatItem("Goal", "Build", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f), contentColor = Color.Red)
        ) {
            Icon(Icons.Default.Logout, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("LOGOUT", fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(20.dp), color = CardBackground, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label.uppercase(), color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}
