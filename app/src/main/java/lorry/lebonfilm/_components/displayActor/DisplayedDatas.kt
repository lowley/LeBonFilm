package lorry.lebonfilm._components.displayActor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import lorry.lebonfilm._repos.ActorFilmsManager
import lorry.lebonfilm._repos.CommonResponseBuilders
import org.koin.java.KoinJavaComponent.inject

class DisplayedDatas {
    private val actorFilmsManager =
        inject<ActorFilmsManager>(ActorFilmsManager::class.java)

    private val scope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var searchJob: Job? = null

    //nom de l'acteur ou du film
    var name by mutableStateOf<String?>(null)

    //films dans le cas d'un acteur ou d'une recherche par nom du film
    var movies by mutableStateOf<List<CommonResponseBuilders.Movie>?>(null)

    fun close() {
        scope.cancel()
    }

    private var _actorId by mutableStateOf<Int?>(null)

    var actorId: Int?
        get() = _actorId
        set(value) {
            if (_actorId == value) return

            _actorId = value
            searchJob?.cancel()
            movies = null

            if (value == null) return
            searchJob = scope.launch {
                val results = withContext(Dispatchers.IO) {
                    actorFilmsManager.value.search(value)?.results
                }

                movies = results
            }
        }
}