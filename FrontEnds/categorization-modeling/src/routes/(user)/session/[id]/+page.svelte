<script lang="ts">
    import { onMount } from "svelte";
    import { page } from "$app/stores";
    import { get } from "svelte/store";
    import Help from "$lib/components/Help.svelte";
    import PartTwoHelp from "$lib/components/PartTwoHelp.svelte";

    let sessionId = get(page).params.id;
    let firstName = "";
    let trialNumber = 0;
    let phase = 0;
    let imageUrl = "";
    let imageNum = "";
    let feedback = "";
    let loading = true;
    let showHelp = true;

    let startTime = 0;

    let firstLoad = true;

    onMount(async () => {
        const res = await fetch(`/api/session/${sessionId}`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
        });

        if (res.ok) {
            const data = await res.json();
            firstName = data.firstName;
            phase = data.phase;
            trialNumber = data.trialNumber;
            await fetchTrial();
        } else {
            feedback =
                "Invalid session ID. Please check your URL or inform Jaden and Conor.";
        }
    });

    async function fetchTrial() {
        const res = await fetch(`/api/trial/${sessionId}/${trialNumber}`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
        });
        if (res.ok) {
            const data = await res.json();
            imageUrl = data.imageUrl;
            imageNum = data.imageNum;
            loading = false;
            feedback = "";
            startTime = Date.now();
        } else {
            feedback =
                "Error fetching trial data. Please try again in a few seconds or inform Jaden and Conor.";
        }
    }

    async function handleChoice(choice: "eat" | "discard") {
        loading = true;
        imageUrl = "";
        const res = await fetch(`/api/submit/${sessionId}/${trialNumber}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify({
                choice: choice,
                timeTaken: Date.now() - startTime,
            }),
        });
        const data = await res.json();
        if (res.ok) {
            feedback = data.feedback;
            const redir = data.redir;
            trialNumber += 1;

            if (redir == "phaseOne") {
                phase += 1;
                firstLoad = true;
                showHelp = true;
                trialNumber = 0;
            } else if (redir == "end") {
                window.location.href = "/endTrial/" + sessionId;
                return;
            } else if (redir == "trainingend") {
                window.location.href = "/endTraining";
                return;
            }
            setTimeout(fetchTrial, 2000);
        } else {
            feedback =
                "Error submitting choice. Please try again later or inform Jaden and Conor.";
        }
    }

    function toggleHelp() {
        if (firstLoad) {
            startTime = Date.now();
            firstLoad = false;
        }
        showHelp = !showHelp;
    }
</script>

<title>Session {sessionId}</title>

<main class="session-container">
    <header class="session-header">
        <div class="session-info">
            Session: {sessionId} | {firstName} | {(phase === -1) ? "Training" : ((phase === 0) ? "Part 1" : "Part 2")} | Trial: {trialNumber + 1} 
        </div>
        <a href="#" class="help-link" on:click={toggleHelp}> Help </a>
    </header>

    {#if phase < 1}
        <Help visible={showHelp} onClose={() => (showHelp = false)} />
    {:else}
        <PartTwoHelp
            {firstLoad}
            visible={showHelp}
            onClose={() => (showHelp = false)}
        />
    {/if}

    {#if loading}
        <p>Loading...</p>
    {:else}
        <h2>Trial {trialNumber + 1}</h2>
        {#if phase < 1}
            <p>Is this fruit edible?</p>
        {:else}
            <p>Is this flower pistillate or staminate?</p>
        {/if}
    {/if}

    {#if imageUrl}
        <img src={imageUrl} alt="Trial Image {imageNum}" class="trial-image" />
    {/if}

    <div class="button-row">
        {#if phase < 1}
            <button
                class="choice-button eat"
                on:click={() => handleChoice("eat")}
                disabled={loading}
            >
                Eat
            </button>
            <button
                class="choice-button discard"
                on:click={() => handleChoice("discard")}
                disabled={loading}
            >
                Discard
            </button>
        {:else}
            <button
                class="choice-button sex"
                on:click={() => handleChoice("eat")}
                disabled={loading}
            >
                Pistillate
            </button>
            <button
                class="choice-button sex"
                on:click={() => handleChoice("discard")}
                disabled={loading}
            >
                Staminate
            </button>
        {/if}
    </div>

    {#if feedback}
        <p class="feedback">{feedback}</p>
    {/if}
</main>

<style>
    .session-container {
        padding: 1.5rem;
        max-width: 50%;
        margin: 0 auto;
        text-align: center;
        font-family: Arial, Helvetica, sans-serif;
    }

    .session-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 1rem;
        font-size: 0.9rem;
        color: #333;
    }

    .help-link {
        color: #2ad2c9;
        text-decoration: none;
    }

    .help-link:hover {
        text-decoration: underline;
    }

    .trial-image {
        max-height: 600px;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
        margin: 1rem auto;
        display: block;
    }

    .button-row {
        margin-top: 1rem;
    }

    .choice-button {
        padding: 0.6rem 1.2rem;
        margin: 0 0.5rem;
        border: none;
        border-radius: 6px;
        font-size: 1rem;
        cursor: pointer;
        color: white;
    }

    .choice-button.eat {
        background-color: #4caf50;
        border: 3px solid #3a3a3a;
        color: #2b2b2b;
    }

    .choice-button.discard {
        background-color: #f44336;
    }

    .choice-button.sex {
        background-color: #d3d3d3;
        color: #2b2b2b;
        border: 3px solid #3a3a3a;
    }

    .choice-button:disabled {
        opacity: 0.6;
        cursor: not-allowed;
    }

    .feedback {
        margin-top: 1rem;
        font-size: 1.1rem;
        font-weight: 600;
    }
</style>
