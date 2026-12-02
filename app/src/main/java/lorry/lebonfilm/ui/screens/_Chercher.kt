package lorry.lebonfilm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation.Companion.keyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import lorry.lebonfilm._components.displayActor.DisplayedDatas
import lorry.lebonfilm.ui.screens.Screens.NavigationState
import lorry.lebonfilm._repos.ActorManager
import lorry.lebonfilm._repos.ActorResponse
import lorry.lebonfilm._repos.MoviesResponse
import lorry.lebonfilm.activityScope
import lorry.lebonfilm.colors
import org.koin.java.KoinJavaComponent.inject
import kotlin.getValue


class SearchThings {

    var searchedActor: MutableState<String> = mutableStateOf("")
    var searchedMovie: MutableState<String> = mutableStateOf("")
    val actorManager: ActorManager by inject(ActorManager::class.java)

    @Composable
    fun SearchActorScreen(
        padding: PaddingValues,
        hideKeyboard: () -> Unit
    ) {
        searchedActor = rememberSaveable { mutableStateOf("") }
        searchedMovie = rememberSaveable { mutableStateOf("") }
        var candidateActors: MutableState<ActorResponse?> =
            rememberSaveable { mutableStateOf(null) }
        var candidateMovies: MutableState<MoviesResponse?> =
            rememberSaveable { mutableStateOf(null) }

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 10.dp)
        ) {
            SearchActor(searchedActor, candidateActors, hideKeyboard, candidateMovies)
            Spacer(modifier = Modifier.height(5.dp))
            SearchMovie(searchedMovie, candidateMovies, hideKeyboard, candidateActors)
            Spacer(modifier = Modifier.height(20.dp))

            candidateActors.value?.let {
                DisplayCandidateActors(candidateActors)
            }
            candidateMovies.value?.let {
                DisplayCandidateMovies(candidateMovies)
            }

        }
    }

    @Composable
    fun SearchActor(
        searchedActor: MutableState<String>,
        candidateActors: MutableState<ActorResponse?>,
        hideKeyboard: () -> Unit,
        candidateMovies: MutableState<MoviesResponse?>
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.secondary)
                .padding(vertical = 10.dp, horizontal = 10.dp)
        ) {
            Text(
                text = "Rechercher un acteur",
                fontWeight = Bold,
                modifier = Modifier
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                TextField(
                    value = searchedActor.value,
                    onValueChange = { searchedActor.value = it },
                    //label = { Text("Acteur") },
                    placeholder = @Composable { Text("Nom") },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = colors.tertiary,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(top = 5.dp)
                )

                SearchButton(searchedActor, {
                    candidateActors.value = null
                    candidateMovies.value = null
                    candidateActors.value = actorManager.searchPerson(searchedActor.value)
                })
                ClearButton(searchedMovie, {
                    candidateActors.value = null
                })
            }
        }
    }

    @Composable
    fun SearchMovie(
        searchedMovie: MutableState<String>,
        candidateMovies: MutableState<MoviesResponse?>,
        hideKeyboard: () -> Unit,
        candidateActors: MutableState<ActorResponse?>
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.secondary)
                .padding(vertical = 10.dp, horizontal = 10.dp)
        ) {
            val displayedDatas: DisplayedDatas by inject(DisplayedDatas::class.java)
            val navigationState: NavigationState by inject(NavigationState::class.java)

            Text(
                text = "Rechercher un film",
                fontWeight = Bold,
                modifier = Modifier
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                TextField(
                    value = searchedMovie.value,
                    onValueChange = { searchedMovie.value = it },
                    //label = { Text("Acteur") },
                    placeholder = @Composable { Text("Nom") },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = colors.tertiary,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(top = 5.dp)
                )


                SearchButton(searchedMovie, {
                    candidateActors.value = null
                    candidateMovies.value = null
                    displayedDatas.movies = actorManager.searchAny(searchedMovie.value)?.results
                    displayedDatas.name = searchedMovie.value
                    navigationState.currentScreen = Screens.listOfScreens
                        .first { it.label == "Acteur" }

                })
                ClearButton(searchedMovie, {
                    candidateMovies.value = null
                })
            }
        }
    }

    @Composable
    private fun SearchButton(
        searchedStuff: MutableState<String>,
        changeCandidates: suspend () -> Unit
    ) {
        val clavier = LocalSoftwareKeyboardController.current

        Button(
            modifier = Modifier.padding(start = 5.dp),
            onClick = {
                if (searchedStuff.value.isEmpty())
                    return@Button


                clavier?.hide()
                activityScope.launch {
                    changeCandidates()
                    //candidateActors.value = actorManager.searchPerson(searchedActor.value)
                }
            }
        ) {
            Text(
                modifier = Modifier,
                text = "Chercher"
            )
        }
    }

    @Composable
    private fun ClearButton(
        searchedActor: MutableState<String>,
        changeCandidates: suspend () -> Unit
    ) {
        Button(
            modifier = Modifier.padding(start = 5.dp),
            onClick = {
                if (searchedActor.value.isEmpty())
                    return@Button


                searchedActor.value = ""
            }
        ) {
            Text(
                modifier = Modifier.align(CenterVertically),
                textAlign = TextAlign.Center,
                text = "x"
            )
        }
    }

    @Composable
    fun DisplayCandidateActors(
        candidateActors: MutableState<ActorResponse?>
    ) {
        val displayedActor: DisplayedDatas by inject(DisplayedDatas::class.java)
        val navigationState: NavigationState by inject(NavigationState::class.java)

        if (candidateActors.value != null) {
            Text(
                text = "Candidats",
                fontWeight = Bold,
                modifier = Modifier
            )

            Spacer(modifier = Modifier.height(5.dp))
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
        ) {
            candidateActors.value?.results
                ?.take(10)
                ?.forEach { candidate ->
                    Card(
                        modifier = Modifier,
                        onClick = {
                            displayedActor.actorId = candidate.id
                            displayedActor.name = candidate.name
                            navigationState.currentScreen = Screens.listOfScreens
                                .first { it.label == "Acteur" }
                        }
                    ) {
                        Text(
                            modifier = Modifier.padding(bottom = 0.dp),
                            text = candidate.name,
                            fontSize = 16.sp,
                            fontWeight = Bold
                        )

                        Column() {
                            candidate.known_for_department?.let { dep ->
                                Text(
                                    modifier = Modifier.padding(top = 0.dp, bottom = 0.dp),
                                    text = dep,
                                    fontSize = 10.sp
                                )
                            }

                            candidate.popularity?.let { popularity ->
                                Text(
                                    modifier = Modifier.padding(top = 0.dp),
                                    text = "$popularity",
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
        }
    }

    @Composable
    fun DisplayCandidateMovies(
        candidateMovies: MutableState<MoviesResponse?>
    ) {
        val displayedActor: DisplayedDatas by inject(DisplayedDatas::class.java)
        val navigationState: NavigationState by inject(NavigationState::class.java)

        if (candidateMovies.value != null) {
            Text(
                text = "Candidats",
                fontWeight = Bold,
                modifier = Modifier
            )

            Spacer(modifier = Modifier.height(5.dp))
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
        ) {
            candidateMovies.value?.results
                ?.take(10)
                ?.forEach { candidate ->
                    Card(
                        modifier = Modifier,
                        onClick = {
                            displayedActor.actorId = candidate.id
                            displayedActor.name = candidate.title
                            navigationState.currentScreen = Screens.listOfScreens
                                .first { it.label == "Acteur" }
                        }
                    ) {
                        Text(
                            modifier = Modifier.padding(bottom = 0.dp),
                            text = candidate.title ?: "",
                            fontSize = 16.sp,
                            fontWeight = Bold
                        )

                        Column() {
                            candidate.popularity?.let { popularity ->
                                Text(
                                    modifier = Modifier.padding(top = 0.dp),
                                    text = "$popularity",
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
        }
    }

    @Composable
    fun Card(
        modifier: Modifier = Modifier,
        onClick: () -> Unit = {},
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surface)
                .padding(5.dp)
                .clickable {
                    onClick()
                }
        ) {
            content()
        }
    }
}