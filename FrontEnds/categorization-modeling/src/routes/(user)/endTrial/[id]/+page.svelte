<script lang="ts">
    import { page } from "$app/stores";
    import { get } from "svelte/store";

    let loading = false;

    let sessionId = get(page).params.id;
    let perceived_rule = "";
    let perceived_question = "";
    let perceived_sex_terms = "";

    async function submit() {

        loading = true;

        let data;

        try {
            const res = await fetch("/api/endTrial/" + sessionId, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    perceived_rule,
                    perceived_question,
                    perceived_sex_terms,
                }),
            });

            data = await res.json();
        } finally {
            loading = false;
            window.location.href = "/endTrial/done";
        }
    }
</script>

<div class="main">
    <h1>Almost there!</h1>
    <h2>Please answer the following questions to the best of your ability.</h2>
    <label
        >For each of the experiment phases, correct categorization was
        determined by a strict logical rule of binary traits. For the last
        phase, with the flowers, what do you think that rule was?
        <br /><textarea
            name="perceived_flower_rule"
            bind:value={perceived_rule}
            rows="3"
            cols="30"
        ></textarea>
    </label>
    <br />
    <label
        >What question do you believe each experiment phase (fruits, flowers)
        was attempting to test?
        <br /><textarea
            name="perceived_question"
            bind:value={perceived_question}
            rows="5"
            cols="30"
        ></textarea>
    </label>
    <br />
    <label
        >In the introduction to the second experimental phase, the categories of
        flowers were explained. What do you believe "Pistillate" and "Staminate"
        mean?
        <br /><textarea
            name="perceived_sex_terms"
            bind:value={perceived_sex_terms}
            rows="3"
            cols="30"
        ></textarea>
    </label>
    <br />
    <button on:click={submit}>Submit</button>
    {#if loading}
        <h2>Loading... One moment please.</h2>
    {/if}
</div>

<style>
    .main {
        margin: auto;
        max-width: 60%;
        padding: 1rem;
        border: 2px solid #32006e;
        border-radius: 8px;
        background-color: #e8e3d3;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
    }
</style>
