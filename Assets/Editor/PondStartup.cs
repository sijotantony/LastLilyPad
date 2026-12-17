using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine.SceneManagement;

static class PondStartup
{
    [InitializeOnLoadMethod]
    static void Initialize()
    {
        EditorApplication.delayCall += () =>
        {
            if (EditorApplication.isPlayingOrWillChangePlaymode ||
                SessionState.GetBool("TheLastLilyPad.Opened", false)) return;
            SessionState.SetBool("TheLastLilyPad.Opened", true);
            var current = SceneManager.GetActiveScene();
            if (SceneManager.sceneCount == 1 && current.isLoaded &&
                !current.isDirty && string.IsNullOrEmpty(current.path))
                EditorSceneManager.OpenScene("Assets/Scenes/TheLastLilyPad.unity");
        };
    }
}

