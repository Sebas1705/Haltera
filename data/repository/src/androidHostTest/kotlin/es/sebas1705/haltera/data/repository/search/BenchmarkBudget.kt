package es.sebas1705.haltera.data.repository.search

/**
 * How much slower the search benchmarks may run on this machine.
 *
 * The budgets are set for a developer machine or the self-hosted CI runner. GitHub-hosted runners (pull requests)
 * are shared, several times slower and noisy, so there the budget only catches a gross regression (a quadratic
 * ranking, an index rebuilt per query) instead of failing at random.
 */
internal val benchmarkBudgetScale: Int =
    if (System.getenv("RUNNER_ENVIRONMENT") == "github-hosted") 4 else 1
