<script>
    import "$lib/helpPages.css";

    export let visible = false;
    export let onClose = () => {};
</script>

{#if visible}
    <div class="overlay" on:click={onClose}>
        <div class="popup" on:click|stopPropagation>
            <button class="close-button" on:click={onClose}>X</button>
            <h2>Welcome to the Categorization Modeling study!</h2>
            <p>
                In this task, you'll sort cartoon images of fruits into "edible"
                or "inedible" categories.<br />
                The edibility is determined by a hidden rule based on fruit traits.
            </p>
            <p>Each fruit varies by four features:</p>
            <ul>
                <li>Shape: Apple- or Pear-shaped</li>
                <li>Color: Orange or Blue</li>
                <li>Spots: Present or Absent</li>
                <li>Stem: Present or Absent</li>
            </ul>
            <p>
                After seeing an image, choose whether to "eat" or "discard" it.
                You'll get immediate feedback whether you took appropriate
                action or not.<br />
                Your goal is to learn the hidden rule and apply it later in the session.
                The rule may involve one or multiple features.
            </p>
            <h3>Example</h3>
            <img
                src="/images/fruit/0101.svg"
                alt="Example Image"
                class="example-image"
            />
            <p>
                In this example, the fruit is Apple-shaped, blue, has no spots,
                and has a stem. If, say, you thought the rule was that all blue
                fruits with stems were edible, you would choose to "Eat" this
                fruit.
            </p>
            <button class="letsgo-button" on:click={onClose}>Let's go!</button>
        </div>
    </div>
{/if}