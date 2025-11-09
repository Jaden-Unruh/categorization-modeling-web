<script>
    import "$lib/helpPages.css";

    export let visible = false;
    export let onClose = () => {};
    export let firstLoad = false;
</script>

{#if visible}
    <div class="overlay" on:click={onClose}>
        <div class="popup" on:click|stopPropagation>
            <button class="close-button" on:click={onClose}>X</button>
            <h2>Part Two</h2>
            {#if firstLoad}
                <p>Nicely done! If you'd like to take a brief break before beginning part two, remain on this page.</p><br /><br />
            {/if}
            <p>
                This portion of the experiment will look a little different. Instead of sorting fruits, you'll be sorting flowers. Instead of edibility, you'll be sorting the flowers into "Male" and "Female".<br />
                Sex is, as fruit edibility was, determined by a hidden rule based on flower traits.
            </p>
            <p>Each flower varies by five features:</p>
            <ul>
                <li>Color: Blue or Pink</li>
                <li>Size: Large or Small</li>
                <li>Petal shape: Rounded or Angular</li>
                <li>Thorns: Present or Absent</li>
                <li>Leaves: Present or Absent</li>
            </ul>
            <p>
                After seeing each flower, again make a choice. You'll get immediate feedback.<br />
                Again, your goal is to learn the hidden rule and apply it later in the session. <br />
                Your rule for this portion is not related to the rule for the previous portion of the study.
            </p>
            <h3>Example</h3>
            <img
                src="/images/flowers/00110.svg"
                alt="Example Image"
                class="example-image"
            />
            <p>In this example, the fruit is small, has leaves, is pink, has angular petals, and has no thorns.</p>
            <button class="letsgo-button" on:click={onClose}>Let's go!</button>
        </div>
    </div>
{/if}