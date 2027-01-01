package es.sebas1705.haltera.data.repository.search

/**
 * How much slower the search benchmarks may run on this machine.
 *
 * The budgets are set for a developer machine. On CI they only have to catch a gross regression (a quadratic
 * ranking, an index rebuilt per query) instead of failing at random. GitHub-hosted runners (pull requests) are
 * shared, several times slower and noisy. The self-hosted runner is the owner's PC: the same benchmark has taken
 * from under 1 s to almost 6 s there, depending on what else the machine and the build are doing.
 */
internal val benchmarkBudgetScale: Int = when (System.getenv("RUNNER_ENVIRONMENT")) {
    "github-hosted" -> 4
    "self-hosted" -> 2
    else -> 1
}
