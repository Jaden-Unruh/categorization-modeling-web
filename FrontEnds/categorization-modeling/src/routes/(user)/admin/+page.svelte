<script lang="ts">
    import { onMount } from "svelte";

    let loading = false;
    let loadingList = true;
    let first1 = "";
    let last1 = "";
    let first2 = "";
    let last2 = "";
    let pair = false;
    let training = false;
    let group = -1;
    let manual = false;
    let error: string | null = null;
    let result: unknown = null;
    let admit = false;
    let word = "";

    let keys: any[] = [];

    async function handleSubmit(event: SubmitEvent) {
        event.preventDefault();
        loading = true;
        error = null;
        result = null;

        if (manual && group == -1) {
            alert(
                "Leaving group as '-1' is the default and will result in the server automatically assigning a group. Uncheck manual assignment if this is the desired behavior. This entry was not submitted and no key has been generated.",
            );
            return;
        }

        if (pair && (first2 == "" || last2 == "")) {
            alert(
                "First and last name required for both participants. If only one participant is present, uncheck 'pair'. This entry was not submitted and no key has been generated.",
            );
            return;
        }

        if (first1 == "" || last1 == "") {
            alert(
                "First and last names required. Please provide both or an intentional placeholder. This entry has not been submitted and no key has been generated.",
            );
            return;
        }

        let data;

        try {
            const res = await fetch("/api/getKey", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ first1, last1, first2, last2, group, training }),
            });

            data = await res.json();
            console.log(data);
        } catch (err) {
            error = (err as Error).message;
        } finally {
            loading = false;
            first1 = "";
            last1 = "";
            first2 = "";
            last2 = "";
            group = -1;
            manual = false;

            alert("Generated key: " + data.assignedKey);

            getKeyList();
        }
    }

    const getKeyList = async () => {
        loadingList = true;
        try {
            const response = await fetch("/api/keyList");
            if (!response.ok) throw new Error(`Error: ${response.statusText}`);
            const data = await response.json();

            keys = Object.entries(data).map(([key, names]) => ({key, names}));
        } catch (err) {
            alert("Error: " + (err as Error).message);
        } finally {
            loadingList = false;
        }
    };

    const checkPass = async () => {
        console.log("Checking password " + word);
        try {
            const response = await fetch("/api/checkPass", {
                method: "POST",
                headers: {"Content-Type": "application/json" },
                body: JSON.stringify({word}),
            });

            admit = response.ok;
        } finally {};
    }

    onMount(getKeyList);
</script>

<div class="main">
    <h1>Admin Dashboard</h1>
    {#if admit}
        <div class="keyGen">
            <h2>Generate a new user key:</h2>
            <form on:submit={handleSubmit}>
                <label>Pair? <input type="checkbox" bind:checked={pair} /></label>
                <br />
                <label>Training? <input type="checkbox" bind:checked={training} /></label>
                <br />
                <label
                    >{#if pair}P1's
                    {/if} First Name
                    <input type="text" bind:value={first1} /></label
                ><br />
                <label
                    >{#if pair}P1's
                    {/if} Last Name <input type="text" bind:value={last1} /></label
                ><br />
                {#if pair}
                    <br />
                    <label
                        >P2's First Name <input
                            type="text"
                            bind:value={first2}
                        /></label
                    ><br />
                    <label
                        >P2's Last Name <input
                            type="text"
                            bind:value={last2}
                        /></label
                    ><br />
                {/if}

                <br />
                <label
                    >Manual group assignment? <input
                        type="checkbox"
                        bind:checked={manual}
                    /></label
                ><br />
                {#if manual}
                    <label>Group <input type="number" bind:value={group} /></label
                    ><br />
                {/if}

                <button type="submit">Get Key</button>
            </form>
        </div>

        <div class="keyList">
            {#if loadingList}
                <p>Loading existing keys...</p>
            {:else}
                <table>
                    <tbody>
                        <tr><th>Key</th><th>Name(s)</th></tr>
                        {#each keys as { key, names }}
                            <tr><td>{key}</td><td>{names}</td></tr>
                        {/each}
                    </tbody>
                </table>
            {/if}
        </div>
    {:else}
        <label>Password <input type="password" bind:value={word} name="password" /></label>
        <button on:click={checkPass}>Enter</button>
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
